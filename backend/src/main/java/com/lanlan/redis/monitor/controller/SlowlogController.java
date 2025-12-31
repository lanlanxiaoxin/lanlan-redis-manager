package com.lanlan.redis.monitor.controller;

import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.monitor.entity.SlowlogRecord;
import com.lanlan.redis.monitor.service.SlowlogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 慢查询日志控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/redis/slowlog")
public class SlowlogController {
    
    @Autowired
    private SlowlogService slowlogService;
    
    /**
     * 获取慢查询日志列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('redis:monitor:query')")
    public Result<List<SlowlogRecord>> getSlowlogs(@RequestParam Long instanceId,
                                                     @RequestParam(defaultValue = "100") Integer limit) {
        List<SlowlogRecord> data = slowlogService.getSlowlogs(instanceId, limit);
        return Result.success(data);
    }
    
    /**
     * 获取慢查询统计
     */
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('redis:monitor:query')")
    public Result<Map<String, Object>> getSlowlogStats(@RequestParam Long instanceId) {
        Map<String, Object> data = slowlogService.getSlowlogStats(instanceId);
        return Result.success(data);
    }
    
    /**
     * 手动采集慢查询日志
     */
    @PostMapping("/collect")
    @PreAuthorize("hasAuthority('redis:monitor:edit')")
    public Result<String> collectSlowlog(@RequestParam Long instanceId,
                                          @RequestParam(defaultValue = "100") Integer limit) {
        slowlogService.collectSlowlog(instanceId, limit);
        return Result.success("采集成功");
    }
    
    /**
     * 清理慢查询日志
     */
    @DeleteMapping("/clean")
    @PreAuthorize("hasAuthority('redis:monitor:delete')")
    public Result<String> cleanSlowlog(@RequestParam Long instanceId,
                                        @RequestParam(defaultValue = "30") Integer days) {
        slowlogService.cleanSlowlog(instanceId, days);
        return Result.success("清理成功");
    }
}

