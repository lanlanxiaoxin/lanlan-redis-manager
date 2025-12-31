package com.lanlan.redis.monitor.service;

import com.lanlan.redis.monitor.entity.SlowlogRecord;

import java.util.List;
import java.util.Map;

/**
 * 慢查询日志服务接口
 *
 * @author lanlan
 */
public interface SlowlogService {
    
    /**
     * 采集实例慢查询日志
     */
    void collectSlowlog(Long instanceId, Integer limit);
    
    /**
     * 获取慢查询日志
     */
    List<SlowlogRecord> getSlowlogs(Long instanceId, Integer limit);
    
    /**
     * 获取慢查询统计
     */
    Map<String, Object> getSlowlogStats(Long instanceId);
    
    /**
     * 清理慢查询日志
     */
    void cleanSlowlog(Long instanceId, Integer days);
}

