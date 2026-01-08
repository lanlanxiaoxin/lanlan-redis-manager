package com.lanlan.redis.auth.controller;

import com.lanlan.redis.auth.entity.RedisPermission;
import com.lanlan.redis.auth.service.SysPermissionService;
import com.lanlan.redis.common.response.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/system/permission")
public class SysPermissionController {

    @Autowired
    private SysPermissionService sysPermissionService;

    /**
     * 获取权限树
     */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<List<RedisPermission>> tree() {
        List<RedisPermission> permissions = sysPermissionService.getPermissionTree();
        return Result.success(permissions);
    }

    /**
     * 根据ID查询权限
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:query')")
    public Result<RedisPermission> getById(@PathVariable Long id) {
        return Result.success(sysPermissionService.getById(id));
    }

    /**
     * 新增权限
     */
    @PostMapping
    @PreAuthorize("hasAuthority('system:permission:add')")
    public Result<String> add(@RequestBody RedisPermission permission) {
        sysPermissionService.save(permission);
        return Result.success("新增成功");
    }

    /**
     * 更新权限
     */
    @PutMapping
    @PreAuthorize("hasAuthority('system:permission:edit')")
    public Result<String> update(@RequestBody RedisPermission permission) {
        sysPermissionService.updateById(permission);
        return Result.success("更新成功");
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:permission:delete')")
    public Result<String> delete(@PathVariable Long id) {
        sysPermissionService.removeById(id);
        return Result.success("删除成功");
    }
}

