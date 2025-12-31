package com.lanlan.redis.data.dto;

import lombok.Data;

/**
 * Key查询请求DTO
 *
 * @author lanlan
 */
@Data
public class KeyQueryRequest {

    /**
     * 实例ID
     */
    private Long instanceId;

    /**
     * 匹配模式
     */
    private String pattern;

    /**
     * 数据库索引
     */
    private Integer database;

    /**
     * 游标
     */
    private String cursor;

    /**
     * 每页大小
     */
    private Integer count;
}

