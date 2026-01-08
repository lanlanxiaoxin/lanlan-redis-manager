package com.lanlan.redis.redis.client;

import com.lanlan.redis.common.constant.RedisConstants;
import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.redis.entity.RedisInstance;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.cluster.RedisClusterClient;
import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Redis客户端工厂
 *
 * @author lanlan
 */
@Slf4j
@Component
public class RedisClientFactory {

    /**
     * 单机/哨兵客户端缓存
     */
    private final Map<Long, RedisClient> standaloneSentinelClients = new ConcurrentHashMap<>();

    /**
     * 集群客户端缓存
     */
    private final Map<Long, RedisClusterClient> clusterClients = new ConcurrentHashMap<>();

    /**
     * 单机/哨兵连接缓存
     */
    private final Map<Long, StatefulRedisConnection<String, String>> standaloneSentinelConnections = new ConcurrentHashMap<>();

    /**
     * 集群连接缓存
     */
    private final Map<Long, StatefulRedisClusterConnection<String, String>> clusterConnections = new ConcurrentHashMap<>();

    /**
     * 获取单机/哨兵连接
     */
    public StatefulRedisConnection<String, String> getStandaloneSentinelConnection(RedisInstance instance) {
        return standaloneSentinelConnections.computeIfAbsent(instance.getId(), key -> {
            RedisClient client = createStandaloneSentinelClient(instance);
            standaloneSentinelClients.put(instance.getId(), client);
            return client.connect();
        });
    }

    /**
     * 获取集群连接
     */
    public StatefulRedisClusterConnection<String, String> getClusterConnection(RedisInstance instance) {
        return clusterConnections.computeIfAbsent(instance.getId(), key -> {
            RedisClusterClient client = createClusterClient(instance);
            clusterClients.put(instance.getId(), client);
            return client.connect();
        });
    }

    /**
     * 创建单机/哨兵客户端
     */
    private RedisClient createStandaloneSentinelClient(RedisInstance instance) {
        RedisURI.Builder builder;
        
        if (RedisConstants.ConnectionType.SENTINEL.equals(instance.getConnectionType())) {
            // 哨兵模式
            builder = RedisURI.builder()
                    .withSentinel(instance.getHost(), instance.getPort())
                    .withSentinelMasterId(instance.getMasterName());
            
            // 添加其他哨兵节点
            if (instance.getSentinelNodes() != null && !instance.getSentinelNodes().isEmpty()) {
                String[] nodes = instance.getSentinelNodes().split(",");
                for (String node : nodes) {
                    String[] parts = node.trim().split(":");
                    if (parts.length == 2) {
                        builder.withSentinel(parts[0], Integer.parseInt(parts[1]));
                    }
                }
            }
        } else {
            // 单机模式
            builder = RedisURI.builder()
                    .withHost(instance.getHost())
                    .withPort(instance.getPort());
            if(StringUtil.isNotBlank(instance.getPassword())){
                builder.withPassword(instance.getPassword());
            }

        }

        // 设置密码
        if (instance.getPassword() != null && !instance.getPassword().isEmpty()) {
            builder.withPassword(instance.getPassword().toCharArray());
        }

        // 设置数据库
        if (instance.getDatabase() != null) {
            builder.withDatabase(instance.getDatabase());
        }

        // 设置超时时间
        if (instance.getConnectionTimeout() != null) {
            builder.withTimeout(Duration.ofMillis(instance.getConnectionTimeout()));
        }

        // 设置SSL
        if (Boolean.TRUE.equals(instance.getSslEnabled())) {
            builder.withSsl(true);
        }

        RedisURI redisURI = builder.build();
        return RedisClient.create(redisURI);
    }

    /**
     * 创建集群客户端
     */
    private RedisClusterClient createClusterClient(RedisInstance instance) {
        List<RedisURI> redisURIs = new ArrayList<>();
        
        // 添加主节点
        RedisURI.Builder mainBuilder = RedisURI.builder()
                .withHost(instance.getHost())
                .withPort(instance.getPort());
        
        if (instance.getPassword() != null && !instance.getPassword().isEmpty()) {
            mainBuilder.withPassword(instance.getPassword().toCharArray());
        }
        
        if (instance.getConnectionTimeout() != null) {
            mainBuilder.withTimeout(Duration.ofMillis(instance.getConnectionTimeout()));
        }
        
        if (Boolean.TRUE.equals(instance.getSslEnabled())) {
            mainBuilder.withSsl(true);
        }
        
        redisURIs.add(mainBuilder.build());
        
        // 添加其他集群节点
        if (instance.getClusterNodes() != null && !instance.getClusterNodes().isEmpty()) {
            String[] nodes = instance.getClusterNodes().split(",");
            for (String node : nodes) {
                String[] parts = node.trim().split(":");
                if (parts.length == 2) {
                    RedisURI.Builder nodeBuilder = RedisURI.builder()
                            .withHost(parts[0])
                            .withPort(Integer.parseInt(parts[1]));
                    
                    if (instance.getPassword() != null && !instance.getPassword().isEmpty()) {
                        nodeBuilder.withPassword(instance.getPassword().toCharArray());
                    }
                    
                    if (instance.getConnectionTimeout() != null) {
                        nodeBuilder.withTimeout(Duration.ofMillis(instance.getConnectionTimeout()));
                    }
                    
                    if (Boolean.TRUE.equals(instance.getSslEnabled())) {
                        nodeBuilder.withSsl(true);
                    }
                    
                    redisURIs.add(nodeBuilder.build());
                }
            }
        }

        return RedisClusterClient.create(redisURIs);
    }

    /**
     * 测试连接
     */
    public boolean testConnection(RedisInstance instance) {
        try {
            if (RedisConstants.ConnectionType.CLUSTER.equals(instance.getConnectionType())) {
                // 集群模式
                RedisClusterClient client = createClusterClient(instance);
                StatefulRedisClusterConnection<String, String> connection = client.connect();
                connection.sync().ping();
                connection.close();
                client.shutdown();
            } else {
                // 单机/哨兵模式
                RedisClient client = createStandaloneSentinelClient(instance);
                StatefulRedisConnection<String, String> connection = client.connect();
                connection.sync().ping();
                connection.close();
                client.shutdown();
            }
            return true;
        } catch (Exception e) {
            log.error("Redis连接测试失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 关闭连接
     */
    public void closeConnection(Long instanceId) {
        // 关闭单机/哨兵连接
        StatefulRedisConnection<String, String> standaloneSentinelConnection = standaloneSentinelConnections.remove(instanceId);
        if (standaloneSentinelConnection != null) {
            standaloneSentinelConnection.close();
        }
        
        RedisClient standaloneSentinelClient = standaloneSentinelClients.remove(instanceId);
        if (standaloneSentinelClient != null) {
            standaloneSentinelClient.shutdown();
        }
        
        // 关闭集群连接
        StatefulRedisClusterConnection<String, String> clusterConnection = clusterConnections.remove(instanceId);
        if (clusterConnection != null) {
            clusterConnection.close();
        }
        
        RedisClusterClient clusterClient = clusterClients.remove(instanceId);
        if (clusterClient != null) {
            clusterClient.shutdown();
        }
    }

    /**
     * 关闭所有连接
     */
    public void closeAllConnections() {
        standaloneSentinelConnections.values().forEach(StatefulRedisConnection::close);
        standaloneSentinelConnections.clear();
        
        standaloneSentinelClients.values().forEach(RedisClient::shutdown);
        standaloneSentinelClients.clear();
        
        clusterConnections.values().forEach(StatefulRedisClusterConnection::close);
        clusterConnections.clear();
        
        clusterClients.values().forEach(RedisClusterClient::shutdown);
        clusterClients.clear();
    }
}

