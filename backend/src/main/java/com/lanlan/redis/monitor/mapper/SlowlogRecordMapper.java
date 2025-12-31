package com.lanlan.redis.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.monitor.entity.SlowlogRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 慢查询日志Mapper
 *
 * @author lanlan
 */
@Mapper
public interface SlowlogRecordMapper extends BaseMapper<SlowlogRecord> {
}

