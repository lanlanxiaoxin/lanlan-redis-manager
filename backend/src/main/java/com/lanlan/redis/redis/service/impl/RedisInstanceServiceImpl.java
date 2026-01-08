package com.lanlan.redis.redis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.redis.client.RedisClientFactory;
import com.lanlan.redis.redis.client.RedisCommandExecutor;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.mapper.RedisInstanceMapper;
import com.lanlan.redis.redis.service.RedisInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Redis实例服务实现
 *
 * @author lanlan
 */
@Service
public class RedisInstanceServiceImpl extends ServiceImpl<RedisInstanceMapper, RedisInstance> 
        implements RedisInstanceService {

    @Autowired
    private RedisClientFactory redisClientFactory;

    @Autowired
    private RedisCommandExecutor redisCommandExecutor;

    @Override
    public boolean testConnection(RedisInstance instance) {

        // 获取真实数据库的instance信息
        RedisInstance realInstance = this.getById(instance.getId());
        return redisClientFactory.testConnection(realInstance);
    }

    @Override
    public boolean testConnection(Long instanceId) {
        RedisInstance instance = this.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }
        return testConnection(instance);
    }

    @Override
    public Map<String, String> getInfo(Long instanceId) {
        return getInfo(instanceId, null);
    }

    @Override
    public Map<String, String> getInfo(Long instanceId, String section) {
        RedisInstance instance = this.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> parseInfo(section != null ? commands.info(section) : commands.info()),
                commands -> parseInfo(section != null ? commands.info(section) : commands.info())
        );
    }

    @Override
    public Map<String, Map<String, String>> getInstanceInfo(Long instanceId) {
        RedisInstance instance = this.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> parseInfoBySection(commands.info()),
                commands -> parseInfoBySection(commands.info())
        );
    }

    @Override
    public void closeConnection(Long instanceId) {
        redisClientFactory.closeConnection(instanceId);
    }

    /**
     * 解析INFO命令结果
     */
    private Map<String, String> parseInfo(String info) {
        Map<String, String> result = new HashMap<>();
        if (info == null || info.isEmpty()) {
            return result;
        }

        String[] lines = info.split("\r\n");
        for (String line : lines) {
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int index = line.indexOf(':');
            if (index > 0) {
                String key = line.substring(0, index);
                String value = line.substring(index + 1);
                result.put(key, value);
            }
        }
        return result;
    }

    /**
     * 解析INFO命令结果（按section分组）
     */
    private Map<String, Map<String, String>> parseInfoBySection(String info) {
        Map<String, Map<String, String>> result = new HashMap<>();
        if (info == null || info.isEmpty()) {
            return result;
        }

        String currentSection = "general";
        Map<String, String> currentSectionData = new HashMap<>();
        result.put(currentSection, currentSectionData);

        String[] lines = info.split("\r?\n");
        for (String line : lines) {
            line = line.trim();
            
            if (line.isEmpty()) {
                continue;
            }
            
            // 识别section标题（以#开头）
            if (line.startsWith("#")) {
                String sectionName = line.substring(1).trim();
                // 移除空格，转换为小写
                if (sectionName.toLowerCase().startsWith("server")) {
                    currentSection = "server";
                } else if (sectionName.toLowerCase().startsWith("clients")) {
                    currentSection = "clients";
                } else if (sectionName.toLowerCase().startsWith("memory")) {
                    currentSection = "memory";
                } else if (sectionName.toLowerCase().startsWith("persistence")) {
                    currentSection = "persistence";
                } else if (sectionName.toLowerCase().startsWith("stats")) {
                    currentSection = "stats";
                } else if (sectionName.toLowerCase().startsWith("replication")) {
                    currentSection = "replication";
                } else if (sectionName.toLowerCase().startsWith("cpu")) {
                    currentSection = "cpu";
                } else if (sectionName.toLowerCase().startsWith("commandstats")) {
                    currentSection = "commandstats";
                } else if (sectionName.toLowerCase().startsWith("cluster")) {
                    currentSection = "cluster";
                } else if (sectionName.toLowerCase().startsWith("keyspace")) {
                    currentSection = "keyspace";
                } else {
                    currentSection = sectionName.toLowerCase().replaceAll("\\s+", "_");
                }
                
                currentSectionData = result.computeIfAbsent(currentSection, k -> new HashMap<>());
                continue;
            }
            
            // 解析key:value
            int index = line.indexOf(':');
            if (index > 0) {
                String key = line.substring(0, index).trim();
                String value = line.substring(index + 1).trim();
                currentSectionData.put(key, value);
            }
        }
        
        return result;
    }
}

