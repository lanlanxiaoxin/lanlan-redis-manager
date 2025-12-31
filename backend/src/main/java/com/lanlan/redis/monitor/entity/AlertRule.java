package com.lanlan.redis.monitor.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 告警规则实体
 *
 * @author lanlan
 */
@Data
@TableName("alert_rule")
public class AlertRule {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 规则名称
     */
    private String name;
    
    /**
     * 实例ID（null表示全局规则）
     */
    private Long instanceId;
    
    /**
     * 指标类型
     */
    private String metricType;
    
    /**
     * 指标名称
     */
    private String metricName;
    
    /**
     * 条件类型（gt/lt/gte/lte/eq/neq）
     */
    private String conditionType;
    
    /**
     * 阈值
     */
    private String thresholdValue;
    
    /**
     * 持续时间（秒）
     */
    private Integer duration;
    
    /**
     * 严重级别（info/warning/error/critical）
     */
    private String severity;
    
    /**
     * 是否启用
     */
    private Boolean enabled;
    
    /**
     * 通知渠道（逗号分隔）
     */
    private String notificationChannels;
    
    /**
     * 规则描述
     */
    private String description;
    
    /**
     * 删除标志
     */
    private Boolean deleted;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 创建者
     */
    private Long createBy;
    
    /**
     * 更新者
     */
    private Long updateBy;
}

