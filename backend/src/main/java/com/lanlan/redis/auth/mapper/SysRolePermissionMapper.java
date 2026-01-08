package com.lanlan.redis.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.auth.entity.RedisRolePermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限关联Mapper
 *
 * @author lanlan
 */
@Mapper
public interface SysRolePermissionMapper extends BaseMapper<RedisRolePermission> {
}

