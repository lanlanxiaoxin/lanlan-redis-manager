package com.lanlan.redis.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lanlan.redis.auth.entity.RedisUser;
import com.lanlan.redis.auth.entity.RedisUserRole;
import com.lanlan.redis.auth.mapper.SysUserMapper;
import com.lanlan.redis.auth.mapper.SysUserRoleMapper;
import com.lanlan.redis.auth.service.SysUserService;
import com.lanlan.redis.common.config.DataSourceContextHolder;
import com.lanlan.redis.common.constant.SystemConstants;
import com.lanlan.redis.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统用户服务实现
 *
 * @author lanlan
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, RedisUser> implements SysUserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    public RedisUser getUserByUsername(String username) {
        LambdaQueryWrapper<RedisUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisUser::getUsername, username);
        wrapper.eq(RedisUser::getDeleted, SystemConstants.DeleteFlag.NOT_DELETED);
        return this.getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RedisUser user, String datasourceType) {
        // 设置数据源
        DataSourceContextHolder.setDataSource(datasourceType);
        
        try {
            // 检查用户名是否存在
            if (getUserByUsername(user.getUsername()) != null) {
                throw new BusinessException("用户名已存在");
            }

            // 加密密码
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setStatus(SystemConstants.UserStatus.NORMAL);
            user.setDatasourceType(datasourceType);

            // 保存用户
            this.save(user);
        } finally {
            DataSourceContextHolder.clearDataSource();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(RedisUser user) {
        // 检查用户名是否存在
        if (getUserByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        // 加密密码
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(SystemConstants.UserStatus.NORMAL);
        }
        
        // 设置默认数据源
        if (user.getDatasourceType() == null) {
            user.setDatasourceType(SystemConstants.DataSourceType.KINGBASE);
        }

        // 保存用户
        this.save(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(RedisUser user) {
        RedisUser existUser = this.getById(user.getId());
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 如果提供了新密码，则加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 不更新密码，保持原密码
            user.setPassword(null);
        }

        // 更新用户
        this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除原有角色
        LambdaQueryWrapper<RedisUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisUserRole::getUserId, userId);
        sysUserRoleMapper.delete(wrapper);

        // 分配新角色
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                RedisUserRole userRole = new RedisUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                sysUserRoleMapper.insert(userRole);
            }
        }
    }

    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        LambdaQueryWrapper<RedisUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RedisUserRole::getUserId, userId);
        List<RedisUserRole> userRoles = sysUserRoleMapper.selectList(wrapper);
        return userRoles.stream()
                .map(RedisUserRole::getRoleId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        // 获取用户信息
        RedisUser user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        // 验证新密码
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new BusinessException("新密码不能为空");
        }

        if (newPassword.length() < 6) {
            throw new BusinessException("新密码长度不能小于6位");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId, String newPassword) {
        // 获取用户信息
        RedisUser user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证新密码
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new BusinessException("新密码不能为空");
        }

        if (newPassword.length() < 6) {
            throw new BusinessException("新密码长度不能小于6位");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }
}

