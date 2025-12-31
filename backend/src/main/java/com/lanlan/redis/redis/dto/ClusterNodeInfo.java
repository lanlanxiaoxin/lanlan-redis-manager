package com.lanlan.redis.redis.dto;

import lombok.Data;

import java.util.List;

/**
 * 集群节点信息
 *
 * @author lanlan
 */
@Data
public class ClusterNodeInfo {
    
    /**
     * 节点ID
     */
    private String nodeId;
    
    /**
     * 节点地址
     */
    private String address;
    
    /**
     * 节点角色（master/slave）
     */
    private String role;
    
    /**
     * 主节点ID（仅从节点有效）
     */
    private String masterId;
    
    /**
     * 节点状态（connected/disconnected）
     */
    private String status;
    
    /**
     * 负责的槽位范围
     */
    private List<String> slots;
    
    /**
     * 从节点列表（仅主节点有效）
     */
    private List<ClusterNodeInfo> slaves;
    
    /**
     * 节点标志
     */
    private List<String> flags;
    
    /**
     * Ping发送时间
     */
    private Long pingSent;
    
    /**
     * Pong接收时间
     */
    private Long pongRecv;
    
    /**
     * 配置纪元
     */
    private Long configEpoch;
    
    /**
     * 连接状态
     */
    private String linkState;
}

