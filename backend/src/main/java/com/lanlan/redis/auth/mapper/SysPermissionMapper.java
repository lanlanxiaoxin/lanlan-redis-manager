package com.lanlan.redis.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.auth.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统权限Mapper
 *
 * @author lanlan
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /**
     * 根据用户ID获取权限列表
     */
    List<SysPermission> selectPermissionsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID获取权限列表
     */
    List<SysPermission> selectPermissionsByRoleId(@Param("roleId") Long roleId);
}

