package com.lanlan.redis.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lanlan.redis.auth.entity.RedisRole;
import com.lanlan.redis.auth.entity.RedisRolePermission;
import com.lanlan.redis.auth.entity.RedisUserRole;
import com.lanlan.redis.auth.mapper.SysRoleMapper;
import com.lanlan.redis.auth.mapper.SysRolePermissionMapper;
import com.lanlan.redis.auth.mapper.SysUserRoleMapper;
import com.lanlan.redis.auth.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统角色服务实现
 *
 * @author lanlan
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, RedisRole> implements SysRoleService {

    @Autowired
    private SysRolePermissionMapper sysRolePermissionMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 删除原有权限
        LambdaQueryWrapper<RedisRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisRolePermission::getRoleId, roleId);
        sysRolePermissionMapper.delete(wrapper);

        // 分配新权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                RedisRolePermission rolePermission = new RedisRolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                sysRolePermissionMapper.insert(rolePermission);
            }
        }
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        LambdaQueryWrapper<RedisRolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisRolePermission::getRoleId, roleId);
        List<RedisRolePermission> rolePermissions = sysRolePermissionMapper.selectList(wrapper);
        return rolePermissions.stream()
                .map(RedisRolePermission::getPermissionId)
                .collect(Collectors.toList());
    }

    @Override
    public List<RedisRole> getRolesByUserId(Long userId) {
        LambdaQueryWrapper<RedisUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisUserRole::getUserId, userId);
        List<RedisUserRole> userRoles = sysUserRoleMapper.selectList(wrapper);
        
        List<Long> roleIds = userRoles.stream()
                .map(RedisUserRole::getRoleId)
                .collect(Collectors.toList());

        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }

        return this.listByIds(roleIds);
    }
}

