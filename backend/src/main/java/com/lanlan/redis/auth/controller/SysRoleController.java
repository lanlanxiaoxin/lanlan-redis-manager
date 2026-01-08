package com.lanlan.redis.auth.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lanlan.redis.auth.entity.RedisRole;
import com.lanlan.redis.auth.service.SysRoleService;
import com.lanlan.redis.common.constant.SystemConstants;
import com.lanlan.redis.common.response.PageResult;
import com.lanlan.redis.common.response.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/system/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:role:query')")
    public PageResult<RedisRole> page(@RequestParam(defaultValue = "1") Long current,
                                      @RequestParam(defaultValue = "10") Long size,
                                      @RequestParam(required = false) String name) {
        Page<RedisRole> page = new Page<>(current, size);
        
        LambdaQueryWrapper<RedisRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), RedisRole::getName, name);
        wrapper.eq(RedisRole::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        wrapper.orderByAsc(RedisRole::getSort);
        
        Page<RedisRole> result = sysRoleService.page(page, wrapper);
        return PageResult.of(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords());
    }

    /**
     * 查询所有角色
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<List<RedisRole>> list() {
        LambdaQueryWrapper<RedisRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisRole::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        wrapper.orderByAsc(RedisRole::getSort);
        return Result.success(sysRoleService.list(wrapper));
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<RedisRole> getById(@PathVariable Long id) {
        return Result.success(sysRoleService.getById(id));
    }

    /**
     * 新增角色
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:role:add')")
    public Result<String> add(@RequestBody RedisRole role) {
        sysRoleService.save(role);
        return Result.success("新增成功");
    }

    /**
     * 更新角色
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:role:edit')")
    public Result<String> update(@RequestBody RedisRole role) {
        sysRoleService.updateById(role);
        return Result.success("更新成功");
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:delete')")
    public Result<String> delete(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 分配权限
     */
    @PostMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('system:role:assign')")
    public Result<String> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        sysRoleService.assignPermissions(id, permissionIds);
        return Result.success("分配成功");
    }

    /**
     * 获取角色的权限ID列表
     */
    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<List<Long>> getPermissionIds(@PathVariable Long id) {
        List<Long> permissionIds = sysRoleService.getPermissionIdsByRoleId(id);
        return Result.success(permissionIds);
    }
}

