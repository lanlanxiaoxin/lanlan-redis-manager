package com.lanlan.redis.data.dto;

import lombok.Data;

/**
 * Key信息响应DTO
 *
 * @author lanlan
 */
@Data
public class KeyInfoResponse {

    /**
     * Key名称
     */
    private String key;

    /**
     * 数据类型
     */
    private String type;

    /**
     * TTL（秒，-1表示永久，-2表示不存在）
     */
    private Long ttl;

    /**
     * 内存占用（字节）
     */
    private Long memory;

    /**
     * 值大小（元素个数或字符串长度）
     */
    private Long size;

    /**
     * 编码方式
     */
    private String encoding;
}

