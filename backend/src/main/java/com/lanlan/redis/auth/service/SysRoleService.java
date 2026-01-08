package com.lanlan.redis.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lanlan.redis.auth.entity.RedisRole;

import java.util.List;

/**
 * 系统角色服务接口
 *
 * @author lanlan
 */
public interface SysRoleService extends IService<RedisRole> {

    /**
     * 分配权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色的权限ID列表
     */
    List<Long> getPermissionIdsByRoleId(Long roleId);

    /**
     * 根据用户ID获取角色列表
     */
    List<RedisRole> getRolesByUserId(Long userId);
}

