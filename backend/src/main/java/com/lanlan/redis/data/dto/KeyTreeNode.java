package com.lanlan.redis.data.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * Key树形节点
 *
 * @author lanlan
 */
@Data
public class KeyTreeNode {
    
    /**
     * 节点ID
     */
    private String id;
    
    /**
     * 节点名称
     */
    private String label;
    
    /**
     * 完整Key路径
     */
    private String fullKey;
    
    /**
     * 是否是叶子节点（真实的Key）
     */
    private Boolean isLeaf;
    
    /**
     * Key类型（仅叶子节点有效）
     */
    private String type;
    
    /**
     * TTL（仅叶子节点有效）
     */
    private Long ttl;
    
    /**
     * 子节点
     */
    private List<KeyTreeNode> children;
    
    public KeyTreeNode() {
        this.children = new ArrayList<>();
    }
    
    public KeyTreeNode(String id, String label, String fullKey, Boolean isLeaf) {
        this.id = id;
        this.label = label;
        this.fullKey = fullKey;
        this.isLeaf = isLeaf;
        this.children = new ArrayList<>();
    }
    
    /**
     * Key信息（类型和TTL）
     */
    @Data
    public static class KeyInfo {
        private String type;
        private Long ttl;
        
        public KeyInfo(String type, Long ttl) {
            this.type = type;
            this.ttl = ttl;
        }
    }
}

