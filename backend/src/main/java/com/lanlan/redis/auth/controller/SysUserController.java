package com.lanlan.redis.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanlan.redis.auth.entity.RedisUser;
import com.lanlan.redis.auth.service.SysUserService;
import com.lanlan.redis.common.annotation.OperationLog;
import com.lanlan.redis.common.constant.SystemConstants;
import com.lanlan.redis.common.response.PageResult;
import com.lanlan.redis.common.response.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:user:query')")
    public PageResult<RedisUser> page(@RequestParam(defaultValue = "1") Long current,
                                      @RequestParam(defaultValue = "10") Long size,
                                      @RequestParam(required = false) String username,
                                      @RequestParam(required = false) Integer status) {
        Page<RedisUser> page = new Page<>(current, size);
        
        LambdaQueryWrapper<RedisUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), RedisUser::getUsername, username);
        wrapper.eq(status != null, RedisUser::getStatus, status);
        wrapper.eq(RedisUser::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        wrapper.orderByDesc(RedisUser::getCreateTime);
        
        Page<RedisUser> result = sysUserService.page(page, wrapper);
        
        // 清除密码字段
        result.getRecords().forEach(user -> user.setPassword(null));
        
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<RedisUser> getById(@PathVariable Long id) {
        RedisUser user = sysUserService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<String> add(@RequestBody RedisUser user) {
        sysUserService.createUser(user);
        return Result.success("新增成功");
    }

    /**
     * 更新用户
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<String> update(@RequestBody RedisUser user) {
        sysUserService.updateUser(user);
        return Result.success("更新成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @OperationLog("删除用户")
    public Result<String> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 分配角色
     */
    @PostMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('system:user:assign')")
    public Result<String> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(id, roleIds);
        return Result.success("分配成功");
    }

    /**
     * 获取用户的角色ID列表
     */
    @GetMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<List<Long>> getRoleIds(@PathVariable Long id) {
        List<Long> roleIds = sysUserService.getRoleIdsByUserId(id);
        return Result.success(roleIds);
    }

    /**
     * 修改密码（用户自己修改）
     */
    @PutMapping("/{id}/change-password")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @OperationLog("修改密码")
    public Result<String> changePassword(@PathVariable Long id, 
                                          @RequestParam String oldPassword, 
                                          @RequestParam String newPassword) {
        sysUserService.changePassword(id, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }

    /**
     * 重置密码（管理员重置）
     */
    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @OperationLog("重置密码")
    public Result<String> resetPassword(@PathVariable Long id, 
                                         @RequestParam String newPassword) {
        sysUserService.resetPassword(id, newPassword);
        return Result.success("密码重置成功");
    }
}

