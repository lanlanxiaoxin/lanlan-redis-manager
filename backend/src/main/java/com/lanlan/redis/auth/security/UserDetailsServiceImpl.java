package com.lanlan.redis.auth.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lanlan.redis.auth.entity.RedisUser;
import com.lanlan.redis.auth.entity.RedisPermission;
import com.lanlan.redis.auth.mapper.SysUserMapper;
import com.lanlan.redis.auth.service.SysPermissionService;
import com.lanlan.redis.common.constant.SystemConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户详情服务实现
 *
 * @author lanlan
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysPermissionService sysPermissionService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        LambdaQueryWrapper<RedisUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisUser::getUsername, username);
        wrapper.eq(RedisUser::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        
        RedisUser user = sysUserMapper.selectOne(wrapper);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查用户状态
        if (user.getStatus().equals(SystemConstants.UserStatus.DISABLED)) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }

        // 获取用户权限
        List<RedisPermission> permissions = sysPermissionService.getPermissionsByUserId(user.getId());
        Collection<? extends GrantedAuthority> authorities = permissions.stream()
                .filter(permission -> permission != null 
                    && "button".equals(permission.getType()) 
                    && permission.getCode() != null 
                    && !permission.getCode().trim().isEmpty())
                .map(permission -> new SimpleGrantedAuthority(permission.getCode()))
                .collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}

