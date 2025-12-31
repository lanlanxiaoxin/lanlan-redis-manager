package com.lanlan.redis.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.common.entity.OperationLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper
 *
 * @author lanlan
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLogEntity> {
}

