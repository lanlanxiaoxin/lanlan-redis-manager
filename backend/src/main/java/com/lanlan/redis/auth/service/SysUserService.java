package com.lanlan.redis.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lanlan.redis.auth.entity.SysUser;

import java.util.List;

/**
 * 系统用户服务接口
 *
 * @author lanlan
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 根据用户名获取用户
     */
    SysUser getUserByUsername(String username);

    /**
     * 注册用户
     */
    void register(SysUser user, String datasourceType);

    /**
     * 创建用户
     */
    void createUser(SysUser user);

    /**
     * 更新用户
     */
    void updateUser(SysUser user);

    /**
     * 分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户的角色ID列表
     */
    List<Long> getRoleIdsByUserId(Long userId);

    /**
     * 修改密码（用户自己修改，需要验证旧密码）
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 重置密码（管理员重置，不需要旧密码）
     */
    void resetPassword(Long userId, String newPassword);
}

