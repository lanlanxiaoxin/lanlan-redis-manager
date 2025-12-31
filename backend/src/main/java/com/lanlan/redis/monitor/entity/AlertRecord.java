package com.lanlan.redis.monitor.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 告警记录实体
 *
 * @author lanlan
 */
@Data
@TableName("alert_record")
public class AlertRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 规则ID
     */
    private Long ruleId;
    
    /**
     * 实例ID
     */
    private Long instanceId;
    
    /**
     * 指标名称
     */
    private String metricName;
    
    /**
     * 指标值
     */
    private String metricValue;
    
    /**
     * 阈值
     */
    private String thresholdValue;
    
    /**
     * 严重级别
     */
    private String severity;
    
    /**
     * 状态（firing/resolved）
     */
    private String status;
    
    /**
     * 告警消息
     */
    private String message;
    
    /**
     * 触发时间
     */
    private LocalDateTime firedAt;
    
    /**
     * 解决时间
     */
    private LocalDateTime resolvedAt;
    
    /**
     * 是否已发送通知
     */
    private Boolean notificationSent;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

