package com.lanlan.redis.redis.controller;

import com.lanlan.redis.common.response.Result;
import com.lanlan.redis.redis.dto.ClusterNodeInfo;
import com.lanlan.redis.redis.service.RedisClusterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Redis集群控制器
 *
 * @author lanlan
 */
@RestController
@RequestMapping("/redis/cluster")
public class RedisClusterController {
    
    @Autowired
    private RedisClusterService redisClusterService;
    
    /**
     * 获取集群拓扑信息
     */
    @GetMapping("/topology")
    @PreAuthorize("hasAuthority('redis:cluster:query')")
    public Result<Map<String, Object>> getTopology(@RequestParam Long instanceId) {
        Map<String, Object> data = redisClusterService.getClusterTopology(instanceId);
        return Result.success(data);
    }
    
    /**
     * 获取集群节点列表
     */
    @GetMapping("/nodes")
    @PreAuthorize("hasAuthority('redis:cluster:query')")
    public Result<List<ClusterNodeInfo>> getNodes(@RequestParam Long instanceId) {
        List<ClusterNodeInfo> data = redisClusterService.getClusterNodes(instanceId);
        return Result.success(data);
    }
    
    /**
     * 获取集群信息
     */
    @GetMapping("/info")
    @PreAuthorize("hasAuthority('redis:cluster:query')")
    public Result<Map<String, String>> getInfo(@RequestParam Long instanceId) {
        Map<String, String> data = redisClusterService.getClusterInfo(instanceId);
        return Result.success(data);
    }
}

