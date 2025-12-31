package com.lanlan.redis.redis.service;

import com.lanlan.redis.redis.dto.ClusterNodeInfo;

import java.util.List;
import java.util.Map;

/**
 * Redis集群服务接口
 *
 * @author lanlan
 */
public interface RedisClusterService {
    
    /**
     * 获取集群拓扑信息
     */
    Map<String, Object> getClusterTopology(Long instanceId);
    
    /**
     * 获取集群节点列表
     */
    List<ClusterNodeInfo> getClusterNodes(Long instanceId);
    
    /**
     * 获取集群信息
     */
    Map<String, String> getClusterInfo(Long instanceId);
}

