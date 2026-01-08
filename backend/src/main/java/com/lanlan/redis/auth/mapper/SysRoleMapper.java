package com.lanlan.redis.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.auth.entity.RedisRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统角色Mapper
 *
 * @author lanlan
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<RedisRole> {
}

