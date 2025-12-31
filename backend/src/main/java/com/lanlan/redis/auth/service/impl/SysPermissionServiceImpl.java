package com.lanlan.redis.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lanlan.redis.auth.entity.SysPermission;
import com.lanlan.redis.auth.mapper.SysPermissionMapper;
import com.lanlan.redis.auth.service.SysPermissionService;
import com.lanlan.redis.common.constant.SystemConstants;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统权限服务实现
 *
 * @author lanlan
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> 
        implements SysPermissionService {

    @Override
    public List<SysPermission> getPermissionsByUserId(Long userId) {
        return this.baseMapper.selectPermissionsByUserId(userId);
    }

    @Override
    public List<SysPermission> getPermissionsByRoleId(Long roleId) {
        return this.baseMapper.selectPermissionsByRoleId(roleId);
    }

    @Override
    public List<SysPermission> getPermissionTree() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        wrapper.orderByAsc(SysPermission::getSort);
        return this.list(wrapper);
    }
}

