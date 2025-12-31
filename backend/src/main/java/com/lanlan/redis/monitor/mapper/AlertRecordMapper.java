package com.lanlan.redis.monitor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.monitor.entity.AlertRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警记录Mapper
 *
 * @author lanlan
 */
@Mapper
public interface AlertRecordMapper extends BaseMapper<AlertRecord> {
}

