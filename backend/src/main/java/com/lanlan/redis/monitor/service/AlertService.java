package com.lanlan.redis.monitor.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.lanlan.redis.monitor.entity.AlertRecord;
import com.lanlan.redis.monitor.entity.AlertRule;

import java.util.List;

/**
 * 告警服务接口
 *
 * @author lanlan
 */
public interface AlertService extends IService<AlertRule> {
    
    /**
     * 检查所有告警规则
     */
    void checkAllRules();
    
    /**
     * 检查指定实例的告警规则
     */
    void checkInstanceRules(Long instanceId);
    
    /**
     * 获取告警记录
     */
    List<AlertRecord> getAlertRecords(Long instanceId, String status, Integer limit);
    
    /**
     * 解决告警
     */
    void resolveAlert(Long recordId);
    
    /**
     * 发送告警通知
     */
    void sendNotification(AlertRecord record, AlertRule rule);
}

