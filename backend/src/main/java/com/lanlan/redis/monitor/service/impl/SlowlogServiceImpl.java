package com.lanlan.redis.monitor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.monitor.entity.SlowlogRecord;
import com.lanlan.redis.monitor.mapper.SlowlogRecordMapper;
import com.lanlan.redis.monitor.service.SlowlogService;
import com.lanlan.redis.redis.client.RedisCommandExecutor;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisInstanceService;
import io.lettuce.core.models.command.CommandDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 慢查询日志服务实现
 *
 * @author lanlan
 */
@Slf4j
@Service
public class SlowlogServiceImpl implements SlowlogService {
    
    @Autowired
    private SlowlogRecordMapper slowlogRecordMapper;
    
    @Autowired
    private RedisInstanceService redisInstanceService;
    
    @Autowired
    private RedisCommandExecutor redisCommandExecutor;
    
    @Override
    public void collectSlowlog(Long instanceId, Integer limit) {
        try {
            RedisInstance instance = redisInstanceService.getById(instanceId);
            if (instance == null) {
                throw new BusinessException("实例不存在");
            }
            
            if (limit == null || limit <= 0) {
                limit = 100;
            }
            
            final int finalLimit = limit;
            
            redisCommandExecutor.executeCommand(
                    instance,
                    commands -> {
                        // 获取慢查询日志
                        List<Object> slowlogs = commands.slowlogGet(finalLimit);
                        
                        for (Object slowlogObj : slowlogs) {
                            if (slowlogObj instanceof List) {
                                List<?> slowlogEntry = (List<?>) slowlogObj;
                                if (slowlogEntry.size() >= 4) {
                                    Long slowlogId = ((Number) slowlogEntry.get(0)).longValue();
                                    Long timestamp = ((Number) slowlogEntry.get(1)).longValue();
                                    Long executionTime = ((Number) slowlogEntry.get(2)).longValue();
                                    List<?> commandArgs = (List<?>) slowlogEntry.get(3);
                                    
                                    // 检查是否已存在
                                    LambdaQueryWrapper<SlowlogRecord> queryWrapper = new LambdaQueryWrapper<>();
                                    queryWrapper.eq(SlowlogRecord::getInstanceId, instanceId)
                                               .eq(SlowlogRecord::getSlowlogId, slowlogId);
                                    
                                    if (slowlogRecordMapper.selectCount(queryWrapper) == 0) {
                                        // 构建命令字符串
                                        String command = commandArgs.stream()
                                                .map(Object::toString)
                                                .collect(Collectors.joining(" "));
                                        
                                        // 限制命令长度
                                        if (command.length() > 1000) {
                                            command = command.substring(0, 1000) + "...";
                                        }
                                        
                                        // 转换时间戳
                                        LocalDateTime occurredAt = LocalDateTime.ofInstant(
                                                Instant.ofEpochSecond(timestamp),
                                                ZoneId.systemDefault()
                                        );
                                        
                                        // 保存记录
                                        SlowlogRecord record = new SlowlogRecord();
                                        record.setInstanceId(instanceId);
                                        record.setSlowlogId(slowlogId);
                                        record.setCommand(command);
                                        record.setExecutionTime(executionTime);
                                        record.setOccurredAt(occurredAt);
                                        
                                        // 如果有客户端信息（Redis 4.0+）
                                        if (slowlogEntry.size() >= 6) {
                                            record.setClientAddr(slowlogEntry.get(4).toString());
                                            record.setClientName(slowlogEntry.get(5).toString());
                                        }
                                        
                                        slowlogRecordMapper.insert(record);
                                    }
                                }
                            }
                        }
                        
                        log.info("采集实例 {} 慢查询日志成功", instanceId);
                        return null;
                    },
                    commands -> {
                        // 集群模式暂不支持
                        log.warn("集群模式暂不支持慢查询日志采集");
                        return null;
                    }
            );
            
        } catch (Exception e) {
            log.error("采集实例 {} 慢查询日志失败", instanceId, e);
        }
    }
    
    @Override
    public List<SlowlogRecord> getSlowlogs(Long instanceId, Integer limit) {
        LambdaQueryWrapper<SlowlogRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SlowlogRecord::getInstanceId, instanceId)
                   .orderByDesc(SlowlogRecord::getOccurredAt);
        
        if (limit != null && limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }
        
        return slowlogRecordMapper.selectList(queryWrapper);
    }
    
    @Override
    public Map<String, Object> getSlowlogStats(Long instanceId) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<SlowlogRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SlowlogRecord::getInstanceId, instanceId);
        
        // 总数
        Long total = slowlogRecordMapper.selectCount(queryWrapper);
        stats.put("total", total);
        
        // 获取最近的慢查询
        queryWrapper.orderByDesc(SlowlogRecord::getOccurredAt).last("LIMIT 100");
        List<SlowlogRecord> records = slowlogRecordMapper.selectList(queryWrapper);
        
        if (!records.isEmpty()) {
            // 平均执行时间
            double avgTime = records.stream()
                    .mapToLong(SlowlogRecord::getExecutionTime)
                    .average()
                    .orElse(0.0);
            stats.put("avgExecutionTime", avgTime);
            
            // 最大执行时间
            Long maxTime = records.stream()
                    .mapToLong(SlowlogRecord::getExecutionTime)
                    .max()
                    .orElse(0L);
            stats.put("maxExecutionTime", maxTime);
            
            // 命令分布统计
            Map<String, Long> commandStats = records.stream()
                    .map(r -> r.getCommand().split(" ")[0])  // 获取命令名称
                    .collect(Collectors.groupingBy(
                            cmd -> cmd,
                            Collectors.counting()
                    ));
            stats.put("commandDistribution", commandStats);
        }
        
        return stats;
    }
    
    @Override
    public void cleanSlowlog(Long instanceId, Integer days) {
        LocalDateTime expireTime = LocalDateTime.now().minusDays(days);
        
        LambdaQueryWrapper<SlowlogRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SlowlogRecord::getInstanceId, instanceId)
                   .lt(SlowlogRecord::getOccurredAt, expireTime);
        
        int count = slowlogRecordMapper.delete(queryWrapper);
        log.info("清理实例 {} 慢查询日志完成，删除 {} 条记录", instanceId, count);
    }
}

