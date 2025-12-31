package com.lanlan.redis.redis.client;

import com.lanlan.redis.common.constant.RedisConstants;
import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.redis.entity.RedisInstance;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import io.lettuce.core.cluster.api.sync.RedisClusterCommands;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Redis命令执行器
 *
 * @author lanlan
 */
@Slf4j
@Component
public class RedisCommandExecutor {

    @Autowired
    private RedisClientFactory redisClientFactory;

    /**
     * 执行命令（单机/哨兵）
     */
    public <T> T executeStandaloneSentinelCommand(RedisInstance instance, CommandCallback<T> callback) {
        StatefulRedisConnection<String, String> connection = null;
        try {
            connection = redisClientFactory.getStandaloneSentinelConnection(instance);
            RedisCommands<String, String> commands = connection.sync();
            return callback.execute(commands);
        } catch (Exception e) {
            log.error("执行Redis命令失败: {}", e.getMessage());
            throw new BusinessException("执行Redis命令失败: " + e.getMessage());
        }
    }

    /**
     * 执行命令（集群）
     */
    public <T> T executeClusterCommand(RedisInstance instance, ClusterCommandCallback<T> callback) {
        StatefulRedisClusterConnection<String, String> connection = null;
        try {
            connection = redisClientFactory.getClusterConnection(instance);
            RedisClusterCommands<String, String> commands = connection.sync();
            return callback.execute(commands);
        } catch (Exception e) {
            log.error("执行Redis集群命令失败: {}", e.getMessage());
            throw new BusinessException("执行Redis集群命令失败: " + e.getMessage());
        }
    }

    /**
     * 根据连接类型执行命令
     */
    public <T> T executeCommand(RedisInstance instance, 
                               CommandCallback<T> standaloneSentinelCallback,
                               ClusterCommandCallback<T> clusterCallback) {
        if (RedisConstants.ConnectionType.CLUSTER.equals(instance.getConnectionType())) {
            return executeClusterCommand(instance, clusterCallback);
        } else {
            return executeStandaloneSentinelCommand(instance, standaloneSentinelCallback);
        }
    }

    /**
     * 命令回调接口（单机/哨兵）
     */
    @FunctionalInterface
    public interface CommandCallback<T> {
        T execute(RedisCommands<String, String> commands);
    }

    /**
     * 命令回调接口（集群）
     */
    @FunctionalInterface
    public interface ClusterCommandCallback<T> {
        T execute(RedisClusterCommands<String, String> commands);
    }
}

