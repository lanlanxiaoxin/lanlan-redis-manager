package com.lanlan.redis.monitor.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 监控服务接口
 *
 * @author lanlan
 */
public interface MonitorService {
    
    /**
     * 采集实例监控指标
     */
    void collectMetrics(Long instanceId);
    
    /**
     * 采集所有实例监控指标
     */
    void collectAllInstancesMetrics();
    
    /**
     * 获取实时监控数据
     */
    Map<String, Map<String, String>> getRealtimeMetrics(Long instanceId);
    
    /**
     * 获取历史监控数据
     */
    List<Map<String, Object>> getHistoryMetrics(Long instanceId, String metricType, String metricName, 
                                                  LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 清理过期数据
     */
    void cleanExpiredMetrics(Integer retentionDays);
}

