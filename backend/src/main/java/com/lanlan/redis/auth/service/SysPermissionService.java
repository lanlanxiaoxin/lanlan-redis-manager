package com.lanlan.redis.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lanlan.redis.auth.entity.RedisPermission;

import java.util.List;

/**
 * 系统权限服务接口
 *
 * @author lanlan
 */
public interface SysPermissionService extends IService<RedisPermission> {

    /**
     * 根据用户ID获取权限列表
     */
    List<RedisPermission> getPermissionsByUserId(Long userId);

    /**
     * 根据角色ID获取权限列表
     */
    List<RedisPermission> getPermissionsByRoleId(Long roleId);

    /**
     * 获取权限树
     */
    List<RedisPermission> getPermissionTree();
}

