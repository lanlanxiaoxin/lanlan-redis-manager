package com.lanlan.redis.monitor.scheduler;

import com.lanlan.redis.monitor.service.AlertService;
import com.lanlan.redis.monitor.service.MonitorService;
import com.lanlan.redis.monitor.service.SlowlogService;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 监控数据采集定时任务
 *
 * @author lanlan
 */
@Slf4j
@Component
public class MonitorScheduler {
    
    @Autowired
    private MonitorService monitorService;
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private SlowlogService slowlogService;
    
    @Autowired
    private RedisInstanceService redisInstanceService;
    
    @Value("${monitor.retention-days:30}")
    private Integer retentionDays;
    
    /**
     * 每分钟采集一次监控数据
     */
    @Scheduled(cron = "0 * * * * ?")
    public void collectMetrics() {
        log.debug("开始定时采集监控数据");
        monitorService.collectAllInstancesMetrics();
    }
    
    /**
     * 每分钟检查一次告警规则
     */
    @Scheduled(cron = "30 * * * * ?")
    public void checkAlertRules() {
        log.debug("开始检查告警规则");
        alertService.checkAllRules();
    }
    
    /**
     * 每5分钟采集一次慢查询日志
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void collectSlowlogs() {
        log.debug("开始采集慢查询日志");
        List<RedisInstance> instances = redisInstanceService.list();
        for (RedisInstance instance : instances) {
            slowlogService.collectSlowlog(instance.getId(), 50);
        }
    }
    
    /**
     * 每天凌晨2点清理过期数据
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredMetrics() {
        log.info("开始清理过期监控数据");
        monitorService.cleanExpiredMetrics(retentionDays);
    }
}

