package com.lanlan.redis.monitor.service.impl;

import com.lanlan.redis.monitor.entity.MonitorMetrics;
import com.lanlan.redis.monitor.mapper.MonitorMetricsMapper;
import com.lanlan.redis.monitor.service.MonitorService;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 监控服务实现
 *
 * @author lanlan
 */
@Slf4j
@Service
public class MonitorServiceImpl implements MonitorService {
    
    @Autowired
    private MonitorMetricsMapper monitorMetricsMapper;
    
    @Autowired
    private RedisInstanceService redisInstanceService;
    
    @Override
    public void collectMetrics(Long instanceId) {
        try {
            RedisInstance instance = redisInstanceService.getById(instanceId);
            if (instance == null) {
                log.warn("实例不存在：{}", instanceId);
                return;
            }
            
            // 获取实例INFO信息
            Map<String, Map<String, String>> info = redisInstanceService.getInstanceInfo(instanceId);
            LocalDateTime collectTime = LocalDateTime.now();
            
            List<MonitorMetrics> metricsList = new ArrayList<>();
            
            // 采集内存指标
            if (info.containsKey("memory")) {
                Map<String, String> memory = info.get("memory");
                addMetric(metricsList, instanceId, "memory", "used_memory", memory.get("used_memory"), collectTime);
                addMetric(metricsList, instanceId, "memory", "used_memory_rss", memory.get("used_memory_rss"), collectTime);
                addMetric(metricsList, instanceId, "memory", "used_memory_peak", memory.get("used_memory_peak"), collectTime);
                addMetric(metricsList, instanceId, "memory", "mem_fragmentation_ratio", memory.get("mem_fragmentation_ratio"), collectTime);
            }
            
            // 采集Stats指标
            if (info.containsKey("stats")) {
                Map<String, String> stats = info.get("stats");
                addMetric(metricsList, instanceId, "stats", "total_connections_received", stats.get("total_connections_received"), collectTime);
                addMetric(metricsList, instanceId, "stats", "total_commands_processed", stats.get("total_commands_processed"), collectTime);
                addMetric(metricsList, instanceId, "stats", "instantaneous_ops_per_sec", stats.get("instantaneous_ops_per_sec"), collectTime);
                addMetric(metricsList, instanceId, "stats", "keyspace_hits", stats.get("keyspace_hits"), collectTime);
                addMetric(metricsList, instanceId, "stats", "keyspace_misses", stats.get("keyspace_misses"), collectTime);
                addMetric(metricsList, instanceId, "stats", "expired_keys", stats.get("expired_keys"), collectTime);
                addMetric(metricsList, instanceId, "stats", "evicted_keys", stats.get("evicted_keys"), collectTime);
            }
            
            // 采集Clients指标
            if (info.containsKey("clients")) {
                Map<String, String> clients = info.get("clients");
                addMetric(metricsList, instanceId, "clients", "connected_clients", clients.get("connected_clients"), collectTime);
                addMetric(metricsList, instanceId, "clients", "blocked_clients", clients.get("blocked_clients"), collectTime);
            }
            
            // 采集CPU指标
            if (info.containsKey("cpu")) {
                Map<String, String> cpu = info.get("cpu");
                addMetric(metricsList, instanceId, "cpu", "used_cpu_sys", cpu.get("used_cpu_sys"), collectTime);
                addMetric(metricsList, instanceId, "cpu", "used_cpu_user", cpu.get("used_cpu_user"), collectTime);
            }
            
            // 批量插入
            for (MonitorMetrics metrics : metricsList) {
                monitorMetricsMapper.insert(metrics);
            }
            
            log.info("采集实例 {} 监控指标成功，共 {} 条", instanceId, metricsList.size());
            
        } catch (Exception e) {
            log.error("采集实例 {} 监控指标失败", instanceId, e);
        }
    }
    
    private void addMetric(List<MonitorMetrics> list, Long instanceId, String type, String name, String value, LocalDateTime time) {
        if (value != null && !value.isEmpty()) {
            MonitorMetrics metrics = new MonitorMetrics();
            metrics.setInstanceId(instanceId);
            metrics.setMetricType(type);
            metrics.setMetricName(name);
            metrics.setMetricValue(value);
            metrics.setCollectTime(time);
            list.add(metrics);
        }
    }
    
    @Override
    public void collectAllInstancesMetrics() {
        List<RedisInstance> instances = redisInstanceService.list();
        log.info("开始采集所有实例监控指标，共 {} 个实例", instances.size());
        
        for (RedisInstance instance : instances) {
            collectMetrics(instance.getId());
        }
        
        log.info("采集所有实例监控指标完成");
    }
    
    @Override
    public Map<String, Map<String, String>> getRealtimeMetrics(Long instanceId) {
        try {
            return redisInstanceService.getInstanceInfo(instanceId);
        } catch (Exception e) {
            log.error("获取实例 {} 实时监控数据失败", instanceId, e);
            return new HashMap<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getHistoryMetrics(Long instanceId, String metricType, String metricName,
                                                         LocalDateTime startTime, LocalDateTime endTime) {
        return monitorMetricsMapper.selectMetricsInRange(instanceId, metricType, metricName, startTime, endTime);
    }
    
    @Override
    public void cleanExpiredMetrics(Integer retentionDays) {
        LocalDateTime expireTime = LocalDateTime.now().minusDays(retentionDays);
        int count = monitorMetricsMapper.deleteExpiredMetrics(expireTime);
        log.info("清理过期监控数据完成，删除 {} 条记录", count);
    }
}

