package com.lanlan.redis.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.auth.entity.RedisPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统权限Mapper
 *
 * @author lanlan
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<RedisPermission> {

    /**
     * 根据用户ID获取权限列表
     */
    List<RedisPermission> selectPermissionsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID获取权限列表
     */
    List<RedisPermission> selectPermissionsByRoleId(@Param("roleId") Long roleId);
}

