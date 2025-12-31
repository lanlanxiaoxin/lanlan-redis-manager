package com.lanlan.redis.monitor.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 慢查询日志记录实体
 *
 * @author lanlan
 */
@Data
@TableName("slowlog_record")
public class SlowlogRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 实例ID
     */
    private Long instanceId;
    
    /**
     * Redis慢查询ID
     */
    private Long slowlogId;
    
    /**
     * 执行的命令
     */
    private String command;
    
    /**
     * 执行时间（微秒）
     */
    private Long executionTime;
    
    /**
     * 发生时间
     */
    private LocalDateTime occurredAt;
    
    /**
     * 客户端地址
     */
    private String clientAddr;
    
    /**
     * 客户端名称
     */
    private String clientName;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

