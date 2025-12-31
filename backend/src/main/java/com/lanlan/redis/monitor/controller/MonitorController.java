package com.lanlan.redis.monitor.controller;

import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.monitor.service.MonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 监控控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/redis/monitor")
public class MonitorController {
    
    @Autowired
    private MonitorService monitorService;
    
    /**
     * 获取实时监控数据
     */
    @GetMapping("/realtime")
    @PreAuthorize("hasAuthority('redis:monitor:query')")
    public Result<Map<String, Map<String, String>>> getRealtimeMetrics(@RequestParam Long instanceId) {
        Map<String, Map<String, String>> data = monitorService.getRealtimeMetrics(instanceId);
        return Result.success(data);
    }
    
    /**
     * 获取历史监控数据
     */
    @GetMapping("/history")
    @PreAuthorize("hasAuthority('redis:monitor:query')")
    public Result<List<Map<String, Object>>> getHistoryMetrics(
            @RequestParam Long instanceId,
            @RequestParam(required = false) String metricType,
            @RequestParam(required = false) String metricName,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<Map<String, Object>> data = monitorService.getHistoryMetrics(
                instanceId, metricType, metricName, startTime, endTime);
        return Result.success(data);
    }
    
    /**
     * 手动触发采集
     */
    @PostMapping("/collect")
    @PreAuthorize("hasAuthority('redis:monitor:edit')")
    public Result<String> collectMetrics(@RequestParam Long instanceId) {
        monitorService.collectMetrics(instanceId);
        return Result.success("采集成功");
    }
    
    /**
     * 手动触发清理过期数据
     */
    @DeleteMapping("/clean")
    @PreAuthorize("hasAuthority('redis:monitor:delete')")
    public Result<String> cleanExpiredMetrics(@RequestParam Integer retentionDays) {
        monitorService.cleanExpiredMetrics(retentionDays);
        return Result.success("清理成功");
    }
}

