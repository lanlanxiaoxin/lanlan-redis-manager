package com.lanlan.redis.redis.service.impl;

import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.redis.client.RedisCommandExecutor;
import com.lanlan.redis.redis.dto.ClusterNodeInfo;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisClusterService;
import com.lanlan.redis.redis.service.RedisInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Redis集群服务实现
 *
 * @author lanlan
 */
@Slf4j
@Service
public class RedisClusterServiceImpl implements RedisClusterService {
    
    @Autowired
    private RedisInstanceService redisInstanceService;
    
    @Autowired
    private RedisCommandExecutor redisCommandExecutor;
    
    @Override
    public Map<String, Object> getClusterTopology(Long instanceId) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }
        
        if (!"cluster".equals(instance.getConnectionType())) {
            throw new BusinessException("该实例不是集群模式");
        }
        
        Map<String, Object> topology = new HashMap<>();
        
        // 获取集群信息
        topology.put("clusterInfo", getClusterInfo(instanceId));
        
        // 获取节点信息
        topology.put("nodes", getClusterNodes(instanceId));
        
        return topology;
    }
    
    @Override
    public List<ClusterNodeInfo> getClusterNodes(Long instanceId) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }
        
        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    throw new BusinessException("单机模式不支持集群拓扑");
                },
                commands -> {
                    // 获取集群节点信息
                    String nodesInfo = commands.clusterNodes();
                    return parseClusterNodes(nodesInfo);
                }
        );
    }
    
    @Override
    public Map<String, String> getClusterInfo(Long instanceId) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }
        
        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    throw new BusinessException("单机模式不支持集群信息");
                },
                commands -> {
                    String info = commands.clusterInfo();
                    return parseClusterInfo(info);
                }
        );
    }
    
    /**
     * 解析集群节点信息
     */
    private List<ClusterNodeInfo> parseClusterNodes(String nodesInfo) {
        List<ClusterNodeInfo> nodes = new ArrayList<>();
        Map<String, ClusterNodeInfo> nodeMap = new HashMap<>();
        
        String[] lines = nodesInfo.split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            
            // 节点信息格式：
            // node_id node_address flags master_id ping_sent pong_recv config_epoch link_state slots
            String[] parts = line.split("\\s+");
            if (parts.length < 8) {
                continue;
            }
            
            ClusterNodeInfo node = new ClusterNodeInfo();
            node.setNodeId(parts[0]);
            node.setAddress(parts[1].split("@")[0]);  // 去掉集群总线端口
            
            // 解析标志
            String[] flags = parts[2].split(",");
            node.setFlags(Arrays.asList(flags));
            
            // 判断角色
            if (Arrays.asList(flags).contains("master")) {
                node.setRole("master");
            } else if (Arrays.asList(flags).contains("slave")) {
                node.setRole("slave");
            }
            
            // 主节点ID
            if (!"-".equals(parts[3])) {
                node.setMasterId(parts[3]);
            }
            
            // Ping/Pong时间
            try {
                node.setPingSent(Long.parseLong(parts[4]));
                node.setPongRecv(Long.parseLong(parts[5]));
            } catch (NumberFormatException e) {
                // 忽略
            }
            
            // 配置纪元
            try {
                node.setConfigEpoch(Long.parseLong(parts[6]));
            } catch (NumberFormatException e) {
                // 忽略
            }
            
            // 连接状态
            node.setLinkState(parts[7]);
            node.setStatus("connected".equals(parts[7]) ? "connected" : "disconnected");
            
            // 解析槽位
            if (parts.length > 8 && "master".equals(node.getRole())) {
                List<String> slots = new ArrayList<>();
                for (int i = 8; i < parts.length; i++) {
                    slots.add(parts[i]);
                }
                node.setSlots(slots);
            }
            
            nodeMap.put(node.getNodeId(), node);
            nodes.add(node);
        }
        
        // 构建主从关系
        for (ClusterNodeInfo node : nodes) {
            if ("master".equals(node.getRole())) {
                List<ClusterNodeInfo> slaves = nodes.stream()
                        .filter(n -> "slave".equals(n.getRole()) && node.getNodeId().equals(n.getMasterId()))
                        .collect(Collectors.toList());
                node.setSlaves(slaves);
            }
        }
        
        return nodes;
    }
    
    /**
     * 解析集群信息
     */
    private Map<String, String> parseClusterInfo(String info) {
        Map<String, String> infoMap = new HashMap<>();
        
        String[] lines = info.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            
            String[] parts = line.split(":");
            if (parts.length == 2) {
                infoMap.put(parts[0].trim(), parts[1].trim());
            }
        }
        
        return infoMap;
    }
}

