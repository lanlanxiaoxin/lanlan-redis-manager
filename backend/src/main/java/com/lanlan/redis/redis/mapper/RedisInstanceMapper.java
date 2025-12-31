package com.lanlan.redis.redis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.redis.entity.RedisInstance;
import org.apache.ibatis.annotations.Mapper;

/**
 * Redis实例Mapper
 *
 * @author lanlan
 */
@Mapper
public interface RedisInstanceMapper extends BaseMapper<RedisInstance> {
}

