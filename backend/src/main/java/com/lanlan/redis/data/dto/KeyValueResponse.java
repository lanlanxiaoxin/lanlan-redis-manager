package com.lanlan.redis.data.dto;

import lombok.Data;

/**
 * Key值响应DTO
 *
 * @author lanlan
 */
@Data
public class KeyValueResponse {

    /**
     * Key名称
     */
    private String key;

    /**
     * 数据类型
     */
    private String type;

    /**
     * TTL（秒）
     */
    private Long ttl;

    /**
     * 值
     */
    private Object value;
}

