package com.lanlan.redis.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.auth.entity.RedisUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联Mapper
 *
 * @author lanlan
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<RedisUserRole> {
}

