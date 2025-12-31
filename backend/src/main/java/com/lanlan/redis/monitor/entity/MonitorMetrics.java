package com.lanlan.redis.monitor.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 监控指标实体
 *
 * @author lanlan
 */
@Data
@TableName("monitor_metrics")
public class MonitorMetrics {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 实例ID
     */
    private Long instanceId;
    
    /**
     * 指标类型（memory, cpu, commands, clients等）
     */
    private String metricType;
    
    /**
     * 指标名称
     */
    private String metricName;
    
    /**
     * 指标值
     */
    private String metricValue;
    
    /**
     * 采集时间
     */
    private LocalDateTime collectTime;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

