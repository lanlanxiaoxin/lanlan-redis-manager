package com.lanlan.redis.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lanlan.redis.monitor.entity.MonitorMetrics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 监控指标Mapper
 *
 * @author lanlan
 */
@Mapper
public interface MonitorMetricsMapper extends BaseMapper<MonitorMetrics> {
    
    /**
     * 查询指定时间范围内的指标数据
     */
    List<Map<String, Object>> selectMetricsInRange(
            @Param("instanceId") Long instanceId,
            @Param("metricType") String metricType,
            @Param("metricName") String metricName,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 删除过期数据
     */
    int deleteExpiredMetrics(@Param("expireTime") LocalDateTime expireTime);
}

