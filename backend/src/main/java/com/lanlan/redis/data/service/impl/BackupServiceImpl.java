package com.lanlan.redis.data.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.data.service.BackupService;
import com.lanlan.redis.data.service.RedisDataService;
import com.lanlan.redis.redis.client.RedisCommandExecutor;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * 数据备份服务实现
 *
 * @author lanlan
 */
@Slf4j
@Service
public class BackupServiceImpl implements BackupService {
    
    @Autowired
    private RedisInstanceService redisInstanceService;
    
    @Autowired
    private RedisCommandExecutor redisCommandExecutor;
    
    @Autowired
    private RedisDataService redisDataService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    public void exportKeys(Long instanceId, List<String> keys, String format, OutputStream outputStream) {
        try {
            List<Map<String, Object>> exportData = new ArrayList<>();
            
            for (String key : keys) {
                try {
                    Map<String, Object> keyData = new HashMap<>();
                    keyData.put("key", key);
                    
                    // 获取key信息
                    com.lanlan.redis.data.dto.KeyInfoResponse keyInfo = redisDataService.getKeyInfo(instanceId, key);
                    keyData.put("type", keyInfo.getType());
                    keyData.put("ttl", keyInfo.getTtl());
                    
                    // 获取key值
                    com.lanlan.redis.data.dto.KeyValueResponse keyValue = redisDataService.getKeyValue(instanceId, key);
                    keyData.put("value", keyValue.getValue());
                    
                    exportData.add(keyData);
                } catch (Exception e) {
                    log.warn("导出Key {} 失败：{}", key, e.getMessage());
                }
            }
            
            // 根据格式输出
            if ("json".equalsIgnoreCase(format)) {
                exportToJson(exportData, outputStream);
            } else {
                throw new BusinessException("不支持的导出格式：" + format);
            }
            
            log.info("导出 {} 个Key完成", keys.size());
            
        } catch (Exception e) {
            log.error("导出数据失败", e);
            throw new BusinessException("导出数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public void exportAll(Long instanceId, String format, OutputStream outputStream) {
        try {
            // 扫描所有Key
            Map<String, Object> scanResult = redisDataService.scanKeys(instanceId, "*", "0", 10000);
            @SuppressWarnings("unchecked")
            List<String> keys = (List<String>) scanResult.get("keys");
            
            exportKeys(instanceId, keys, format, outputStream);
            
        } catch (Exception e) {
            log.error("导出所有数据失败", e);
            throw new BusinessException("导出所有数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public void importData(Long instanceId, String format, InputStream inputStream, Boolean overwrite) {
        try {
            List<Map<String, Object>> importData;
            
            if ("json".equalsIgnoreCase(format)) {
                importData = importFromJson(inputStream);
            } else {
                throw new BusinessException("不支持的导入格式：" + format);
            }
            
            int successCount = 0;
            int skipCount = 0;
            
            for (Map<String, Object> keyData : importData) {
                String key = (String) keyData.get("key");
                String type = (String) keyData.get("type");
                Object value = keyData.get("value");
                Long ttl = keyData.get("ttl") != null ? ((Number) keyData.get("ttl")).longValue() : -1L;
                
                // 检查key是否存在
                boolean exists = false;
                try {
                    redisDataService.getKeyInfo(instanceId, key);
                    exists = true;
                } catch (Exception e) {
                    // Key不存在
                }
                
                if (exists && !overwrite) {
                    skipCount++;
                    continue;
                }
                
                // 根据类型导入数据
                try {
                    if ("string".equals(type)) {
                        redisDataService.setString(instanceId, key, value.toString(), ttl > 0 ? ttl : null);
                    } else if ("hash".equals(type)) {
                        // Hash导入
                        if (value instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, String> hashValue = (Map<String, String>) value;
                            for (Map.Entry<String, String> entry : hashValue.entrySet()) {
                                redisDataService.setHashField(instanceId, key, entry.getKey(), entry.getValue());
                            }
                        }
                    } else if ("list".equals(type)) {
                        // List导入
                        if (value instanceof List) {
                            @SuppressWarnings("unchecked")
                            List<String> listValue = (List<String>) value;
                            redisDataService.rpush(instanceId, key, listValue.toArray(new String[0]));
                        }
                    } else if ("set".equals(type)) {
                        // Set导入
                        if (value instanceof List) {
                            @SuppressWarnings("unchecked")
                            List<String> setValue = (List<String>) value;
                            redisDataService.addSetMembers(instanceId, key, setValue.toArray(new String[0]));
                        }
                    } else if ("zset".equals(type)) {
                        // ZSet导入
                        if (value instanceof List) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> zsetValue = (List<Map<String, Object>>) value;
                            Map<String, Double> members = new HashMap<>();
                            for (Map<String, Object> item : zsetValue) {
                                String member = item.get("value") != null ? item.get("value").toString() : item.get("member").toString();
                                Double score = ((Number) item.get("score")).doubleValue();
                                members.put(member, score);
                            }
                            redisDataService.addZSetMembers(instanceId, key, members);
                        }
                    }
                    
                    // 设置TTL
                    if (ttl > 0) {
                        redisDataService.setExpire(instanceId, key, ttl);
                    }
                    
                    successCount++;
                    
                } catch (Exception e) {
                    log.error("导入Key {} 失败", key, e);
                }
            }
            
            log.info("导入数据完成：成功 {} 个，跳过 {} 个", successCount, skipCount);
            
        } catch (Exception e) {
            log.error("导入数据失败", e);
            throw new BusinessException("导入数据失败：" + e.getMessage());
        }
    }
    
    @Override
    public void triggerRDBBackup(Long instanceId) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }
        
        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    // 触发BGSAVE
                    String result = commands.bgsave();
                    log.info("触发RDB备份：{}", result);
                    return result;
                },
                commands -> {
                    throw new BusinessException("集群模式不支持BGSAVE命令");
                }
        );
    }
    
    @Override
    public String getLastSaveTime(Long instanceId) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }
        
        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    java.util.Date timestamp = commands.lastsave();
                    if (timestamp != null) {
                        LocalDateTime dateTime = LocalDateTime.ofInstant(
                                timestamp.toInstant(),
                                ZoneId.systemDefault()
                        );
                        return dateTime.toString();
                    }
                    return "N/A";
                },
                commands -> {
                    return "N/A";
                }
        );
    }
    
    /**
     * 导出为JSON格式
     */
    private void exportToJson(List<Map<String, Object>> data, OutputStream outputStream) throws IOException {
        try (OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8)) {
            objectMapper.writeValue(writer, data);
            writer.flush();
        }
    }
    
    /**
     * 从JSON格式导入
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> importFromJson(InputStream inputStream) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            return objectMapper.readValue(reader, List.class);
        }
    }
}

