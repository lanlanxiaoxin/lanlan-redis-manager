package com.lanlan.redis.monitor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lanlan.redis.monitor.entity.AlertRecord;
import com.lanlan.redis.monitor.entity.AlertRule;
import com.lanlan.redis.monitor.mapper.AlertRecordMapper;
import com.lanlan.redis.monitor.mapper.AlertRuleMapper;
import com.lanlan.redis.monitor.service.AlertService;
import com.lanlan.redis.monitor.service.MonitorService;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 告警服务实现
 *
 * @author lanlan
 */
@Slf4j
@Service
public class AlertServiceImpl extends ServiceImpl<AlertRuleMapper, AlertRule> implements AlertService {
    
    @Autowired
    private AlertRecordMapper alertRecordMapper;
    
    @Autowired
    private MonitorService monitorService;
    
    @Autowired
    private RedisInstanceService redisInstanceService;
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${alert.email.from:}")
    private String emailFrom;
    
    @Value("${alert.email.to:}")
    private String emailTo;
    
    @Override
    public void checkAllRules() {
        List<RedisInstance> instances = redisInstanceService.list();
        for (RedisInstance instance : instances) {
            checkInstanceRules(instance.getId());
        }
    }
    
    @Override
    public void checkInstanceRules(Long instanceId) {
        try {
            // 获取实例的实时监控数据
            Map<String, Map<String, String>> metrics = monitorService.getRealtimeMetrics(instanceId);
            
            // 获取该实例的启用规则
            LambdaQueryWrapper<AlertRule> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(AlertRule::getEnabled, true)
                       .eq(AlertRule::getDeleted, false)
                       .and(wrapper -> wrapper.eq(AlertRule::getInstanceId, instanceId)
                                             .or()
                                             .isNull(AlertRule::getInstanceId));
            
            List<AlertRule> rules = this.list(queryWrapper);
            
            for (AlertRule rule : rules) {
                checkRule(instanceId, rule, metrics);
            }
            
        } catch (Exception e) {
            log.error("检查实例 {} 告警规则失败", instanceId, e);
        }
    }
    
    /**
     * 检查单个规则
     */
    private void checkRule(Long instanceId, AlertRule rule, Map<String, Map<String, String>> metrics) {
        try {
            // 从metrics中获取对应的指标值
            Object metricValue = getMetricValue(metrics, rule.getMetricType(), rule.getMetricName());
            if (metricValue == null) {
                return;
            }
            
            // 判断是否触发告警
            boolean triggered = evaluateCondition(metricValue, rule.getConditionType(), rule.getThresholdValue());
            
            if (triggered) {
                // 查询是否已有未解决的告警
                LambdaQueryWrapper<AlertRecord> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(AlertRecord::getRuleId, rule.getId())
                           .eq(AlertRecord::getInstanceId, instanceId)
                           .eq(AlertRecord::getStatus, "firing")
                           .orderByDesc(AlertRecord::getFiredAt)
                           .last("LIMIT 1");
                
                AlertRecord existingRecord = alertRecordMapper.selectOne(queryWrapper);
                
                if (existingRecord == null) {
                    // 创建新的告警记录
                    AlertRecord record = new AlertRecord();
                    record.setRuleId(rule.getId());
                    record.setInstanceId(instanceId);
                    record.setMetricName(rule.getMetricName());
                    record.setMetricValue(String.valueOf(metricValue));
                    record.setThresholdValue(rule.getThresholdValue());
                    record.setSeverity(rule.getSeverity());
                    record.setStatus("firing");
                    record.setMessage(buildAlertMessage(rule, metricValue));
                    record.setFiredAt(LocalDateTime.now());
                    record.setNotificationSent(false);
                    
                    alertRecordMapper.insert(record);
                    
                    // 发送通知
                    sendNotification(record, rule);
                    
                    log.warn("触发告警：规则={}, 实例={}, 指标={}, 值={}, 阈值={}",
                            rule.getName(), instanceId, rule.getMetricName(), metricValue, rule.getThresholdValue());
                }
            } else {
                // 检查是否有未解决的告警需要自动恢复
                LambdaQueryWrapper<AlertRecord> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(AlertRecord::getRuleId, rule.getId())
                           .eq(AlertRecord::getInstanceId, instanceId)
                           .eq(AlertRecord::getStatus, "firing");
                
                List<AlertRecord> firingRecords = alertRecordMapper.selectList(queryWrapper);
                for (AlertRecord record : firingRecords) {
                    record.setStatus("resolved");
                    record.setResolvedAt(LocalDateTime.now());
                    alertRecordMapper.updateById(record);
                    
                    log.info("告警已自动恢复：规则={}, 实例={}", rule.getName(), instanceId);
                }
            }
            
        } catch (Exception e) {
            log.error("检查规则 {} 失败", rule.getName(), e);
        }
    }
    
    /**
     * 从metrics中获取指标值
     */
    private Object getMetricValue(Map<String, Map<String, String>> metrics, String metricType, String metricName) {
        if (metrics == null || !metrics.containsKey(metricType)) {
            return null;
        }
        
        Map<String, String> typeData = metrics.get(metricType);
        if (typeData != null) {
            return typeData.get(metricName);
        }
        
        return null;
    }
    
    /**
     * 评估条件是否满足
     */
    private boolean evaluateCondition(Object value, String conditionType, String threshold) {
        try {
            // 尝试转换为数值比较
            double numValue = Double.parseDouble(String.valueOf(value));
            double numThreshold = Double.parseDouble(threshold);
            
            switch (conditionType) {
                case "gt":
                    return numValue > numThreshold;
                case "gte":
                    return numValue >= numThreshold;
                case "lt":
                    return numValue < numThreshold;
                case "lte":
                    return numValue <= numThreshold;
                case "eq":
                    return numValue == numThreshold;
                case "neq":
                    return numValue != numThreshold;
                default:
                    return false;
            }
        } catch (NumberFormatException e) {
            // 字符串比较
            String strValue = String.valueOf(value);
            switch (conditionType) {
                case "eq":
                    return strValue.equals(threshold);
                case "neq":
                    return !strValue.equals(threshold);
                default:
                    return false;
            }
        }
    }
    
    /**
     * 构建告警消息
     */
    private String buildAlertMessage(AlertRule rule, Object value) {
        RedisInstance instance = redisInstanceService.getById(rule.getInstanceId());
        String instanceName = instance != null ? instance.getName() : "未知实例";
        
        return String.format("[%s] Redis实例 '%s' 触发告警：%s %s %s（当前值：%s）",
                rule.getSeverity().toUpperCase(),
                instanceName,
                rule.getMetricName(),
                getConditionDesc(rule.getConditionType()),
                rule.getThresholdValue(),
                value);
    }
    
    private String getConditionDesc(String conditionType) {
        switch (conditionType) {
            case "gt": return "大于";
            case "gte": return "大于等于";
            case "lt": return "小于";
            case "lte": return "小于等于";
            case "eq": return "等于";
            case "neq": return "不等于";
            default: return conditionType;
        }
    }
    
    @Override
    public List<AlertRecord> getAlertRecords(Long instanceId, String status, Integer limit) {
        LambdaQueryWrapper<AlertRecord> queryWrapper = new LambdaQueryWrapper<>();
        
        if (instanceId != null) {
            queryWrapper.eq(AlertRecord::getInstanceId, instanceId);
        }
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq(AlertRecord::getStatus, status);
        }
        
        queryWrapper.orderByDesc(AlertRecord::getFiredAt);
        
        if (limit != null && limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }
        
        return alertRecordMapper.selectList(queryWrapper);
    }
    
    @Override
    public void resolveAlert(Long recordId) {
        AlertRecord record = alertRecordMapper.selectById(recordId);
        if (record != null && "firing".equals(record.getStatus())) {
            record.setStatus("resolved");
            record.setResolvedAt(LocalDateTime.now());
            alertRecordMapper.updateById(record);
        }
    }
    
    @Override
    public void sendNotification(AlertRecord record, AlertRule rule) {
        try {
            if (rule.getNotificationChannels() == null || rule.getNotificationChannels().isEmpty()) {
                return;
            }
            
            String[] channels = rule.getNotificationChannels().split(",");
            
            for (String channel : channels) {
                channel = channel.trim();
                
                if ("email".equals(channel)) {
                    sendEmailNotification(record);
                } else if ("dingtalk".equals(channel)) {
                    sendDingTalkNotification(record);
                } else if ("wechat".equals(channel)) {
                    sendWeChatNotification(record);
                }
            }
            
            // 标记为已发送
            record.setNotificationSent(true);
            alertRecordMapper.updateById(record);
            
        } catch (Exception e) {
            log.error("发送告警通知失败：recordId={}", record.getId(), e);
        }
    }
    
    /**
     * 发送邮件通知
     */
    private void sendEmailNotification(AlertRecord record) {
        if (mailSender == null || emailFrom == null || emailFrom.isEmpty() || emailTo == null || emailTo.isEmpty()) {
            log.warn("邮件配置不完整，跳过邮件通知");
            return;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailFrom);
            message.setTo(emailTo.split(","));
            message.setSubject("[Redis告警] " + record.getSeverity().toUpperCase());
            message.setText(record.getMessage() + "\n\n触发时间：" + record.getFiredAt());
            
            mailSender.send(message);
            log.info("邮件告警通知已发送");
        } catch (Exception e) {
            log.error("发送邮件通知失败", e);
        }
    }
    
    /**
     * 发送钉钉通知
     */
    private void sendDingTalkNotification(AlertRecord record) {
        // TODO: 实现钉钉机器人通知
        log.info("钉钉告警通知（待实现）：{}", record.getMessage());
    }
    
    /**
     * 发送企业微信通知
     */
    private void sendWeChatNotification(AlertRecord record) {
        // TODO: 实现企业微信通知
        log.info("企业微信告警通知（待实现）：{}", record.getMessage());
    }
}

