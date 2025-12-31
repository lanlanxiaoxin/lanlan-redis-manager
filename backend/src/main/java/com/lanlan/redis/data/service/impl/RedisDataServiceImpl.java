package com.lanlan.redis.data.service.impl;

import com.lanlan.redis.common.exception.BusinessException;
import com.lanlan.redis.data.dto.KeyInfoResponse;
import com.lanlan.redis.data.dto.KeyTreeNode;
import com.lanlan.redis.data.dto.KeyValueResponse;
import com.lanlan.redis.data.service.RedisDataService;
import com.lanlan.redis.redis.client.RedisCommandExecutor;
import com.lanlan.redis.redis.entity.RedisInstance;
import com.lanlan.redis.redis.service.RedisInstanceService;
import io.lettuce.core.KeyScanCursor;
import io.lettuce.core.ScanArgs;
import io.lettuce.core.ScoredValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Redis数据服务实现
 *
 * @author lanlan
 */
@Service
public class RedisDataServiceImpl implements RedisDataService {

    @Autowired
    private RedisInstanceService redisInstanceService;

    @Autowired
    private RedisCommandExecutor redisCommandExecutor;

    @Override
    public Map<String, Object> scanKeys(Long instanceId, String pattern, String cursor, Integer count) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    ScanArgs scanArgs = ScanArgs.Builder.matches(pattern != null ? pattern : "*");
                    if (count != null) {
                        scanArgs.limit(count);
                    }

                    KeyScanCursor<String> scanResult = commands.scan(
                            io.lettuce.core.ScanCursor.of(cursor != null ? cursor : "0"),
                            scanArgs
                    );

                    Map<String, Object> result = new HashMap<>();
                    result.put("cursor", scanResult.getCursor());
                    result.put("keys", scanResult.getKeys());
                    result.put("finished", scanResult.isFinished());
                    return result;
                },
                commands -> {
                    // 集群模式暂不支持SCAN
                    throw new BusinessException("集群模式暂不支持SCAN命令，请使用KEYS命令");
                }
        );
    }

    @Override
    public List<KeyTreeNode> getKeyTree(Long instanceId, String pattern, String separator) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        if (separator == null || separator.isEmpty()) {
            separator = ":";
        }

        final String sep = separator;

        List<KeyTreeNode> result = redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    // 获取所有匹配的Key
                    List<String> keys = commands.keys(pattern != null ? pattern : "*");
                    
                    // 构建树形结构
                    return buildKeyTreeForStandalone(keys, sep, commands);
                },
                commands -> {
                    // 集群模式
                    List<String> keys = new ArrayList<>(commands.keys(pattern != null ? pattern : "*"));
                    return buildKeyTreeForCluster(keys, sep, commands);
                }
        );
        return result;
    }

    /**
     * 构建Key树形结构（单机/哨兵模式）
     */
    private List<KeyTreeNode> buildKeyTreeForStandalone(List<String> keys, String separator, io.lettuce.core.api.sync.RedisCommands<String, String> commands) {
        return buildKeyTree(keys, separator, (key) -> {
            try {
                String type = commands.type(key);
                Long ttl = commands.ttl(key);
                return new KeyTreeNode.KeyInfo(type, ttl);
            } catch (Exception e) {
                return new KeyTreeNode.KeyInfo("unknown", -2L);
            }
        });
    }

    /**
     * 构建Key树形结构（集群模式）
     */
    private List<KeyTreeNode> buildKeyTreeForCluster(List<String> keys, String separator, io.lettuce.core.cluster.api.sync.RedisClusterCommands<String, String> commands) {
        return buildKeyTree(keys, separator, (key) -> {
            try {
                String type = commands.type(key);
                Long ttl = commands.ttl(key);
                return new KeyTreeNode.KeyInfo(type, ttl);
            } catch (Exception e) {
                return new KeyTreeNode.KeyInfo("unknown", -2L);
            }
        });
    }

    /**
     * 构建Key树形结构（通用方法）
     */
    private List<KeyTreeNode> buildKeyTree(List<String> keys, String separator, java.util.function.Function<String, KeyTreeNode.KeyInfo> keyInfoProvider) {
        Map<String, KeyTreeNode> nodeMap = new HashMap<>();
        KeyTreeNode root = new KeyTreeNode("root", "root", "", false);
        nodeMap.put("", root);

        for (String key : keys) {
            String[] parts = key.split(separator.equals(":") ? ":" : java.util.regex.Pattern.quote(separator));
            StringBuilder pathBuilder = new StringBuilder();

            for (int i = 0; i < parts.length; i++) {
                String part = parts[i];
                String parentPath = pathBuilder.toString();
                
                if (i > 0) {
                    pathBuilder.append(separator);
                }
                pathBuilder.append(part);
                String currentPath = pathBuilder.toString();

                // 判断是否是叶子节点
                boolean isLeaf = (i == parts.length - 1);

                if (!nodeMap.containsKey(currentPath)) {
                    KeyTreeNode node = new KeyTreeNode(
                            currentPath,
                            part,
                            isLeaf ? key : currentPath,
                            isLeaf
                    );

                    // 如果是叶子节点，获取类型和TTL
                    if (isLeaf) {
                        KeyTreeNode.KeyInfo keyInfo = keyInfoProvider.apply(key);
                        node.setType(keyInfo.getType());
                        node.setTtl(keyInfo.getTtl());
                    }

                    nodeMap.put(currentPath, node);

                    // 添加到父节点
                    KeyTreeNode parentNode = nodeMap.get(parentPath);
                    if (parentNode != null) {
                        parentNode.getChildren().add(node);
                    }
                }
            }
        }

        // 对所有节点的子节点进行排序（文件夹在前，key在后，同类按字母排序）
        sortTreeNodes(root);

        return root.getChildren();
    }

    /**
     * 递归排序树节点
     */
    private void sortTreeNodes(KeyTreeNode node) {
        if (node.getChildren() == null || node.getChildren().isEmpty()) {
            return;
        }

        // 排序：文件夹在前，Key在后；同类型按名称排序
        node.getChildren().sort((a, b) -> {
            if (a.getIsLeaf().equals(b.getIsLeaf())) {
                return a.getLabel().compareToIgnoreCase(b.getLabel());
            }
            return a.getIsLeaf() ? 1 : -1;
        });

        // 递归排序子节点
        for (KeyTreeNode child : node.getChildren()) {
            sortTreeNodes(child);
        }
    }

    @Override
    public KeyInfoResponse getKeyInfo(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    KeyInfoResponse info = new KeyInfoResponse();
                    info.setKey(key);
                    info.setType(commands.type(key));
                    info.setTtl(commands.ttl(key));

                    // 获取内存占用
                    try {
                        info.setMemory(commands.memoryUsage(key));
                    } catch (Exception e) {
                        info.setMemory(0L);
                    }

                    // 获取大小
                    String type = info.getType();
                    switch (type) {
                        case "string":
                            info.setSize((long) commands.strlen(key));
                            break;
                        case "hash":
                            info.setSize(commands.hlen(key));
                            break;
                        case "list":
                            info.setSize(commands.llen(key));
                            break;
                        case "set":
                            info.setSize(commands.scard(key));
                            break;
                        case "zset":
                            info.setSize(commands.zcard(key));
                            break;
                        default:
                            info.setSize(0L);
                    }

                    return info;
                },
                commands -> {
                    KeyInfoResponse info = new KeyInfoResponse();
                    info.setKey(key);
                    info.setType(commands.type(key));
                    info.setTtl(commands.ttl(key));
                    return info;
                }
        );
    }

    @Override
    public KeyValueResponse getKeyValue(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    KeyValueResponse response = new KeyValueResponse();
                    response.setKey(key);
                    
                    String type = commands.type(key);
                    response.setType(type);
                    response.setTtl(commands.ttl(key));

                    Object value;
                    switch (type) {
                        case "string":
                            value = commands.get(key);
                            break;
                        case "hash":
                            value = commands.hgetall(key);
                            break;
                        case "list":
                            value = commands.lrange(key, 0, -1);
                            break;
                        case "set":
                            value = commands.smembers(key);
                            break;
                        case "zset":
                            value = commands.zrangeWithScores(key, 0, -1);
                            break;
                        default:
                            value = null;
                    }

                    response.setValue(value);
                    return response;
                },
                commands -> {
                    KeyValueResponse response = new KeyValueResponse();
                    response.setKey(key);
                    response.setType(commands.type(key));
                    response.setTtl(commands.ttl(key));
                    
                    // 集群模式简化处理
                    response.setValue(commands.get(key));
                    return response;
                }
        );
    }

    @Override
    public Long deleteKeys(Long instanceId, List<String> keys) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.del(keys.toArray(new String[0])),
                commands -> commands.del(keys.toArray(new String[0]))
        );
    }

    @Override
    public void renameKey(Long instanceId, String oldKey, String newKey) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    commands.rename(oldKey, newKey);
                    return null;
                },
                commands -> {
                    commands.rename(oldKey, newKey);
                    return null;
                }
        );
    }

    @Override
    public void setExpire(Long instanceId, String key, Long seconds) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    commands.expire(key, seconds);
                    return null;
                },
                commands -> {
                    commands.expire(key, seconds);
                    return null;
                }
        );
    }

    @Override
    public void persist(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    commands.persist(key);
                    return null;
                },
                commands -> {
                    commands.persist(key);
                    return null;
                }
        );
    }

    @Override
    public String getString(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.get(key),
                commands -> commands.get(key)
        );
    }

    @Override
    public void setString(Long instanceId, String key, String value, Long ttl) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    if (ttl != null && ttl > 0) {
                        commands.setex(key, ttl, value);
                    } else {
                        commands.set(key, value);
                    }
                    return null;
                },
                commands -> {
                    if (ttl != null && ttl > 0) {
                        commands.setex(key, ttl, value);
                    } else {
                        commands.set(key, value);
                    }
                    return null;
                }
        );
    }

    @Override
    public Map<String, String> getHashAll(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.hgetall(key),
                commands -> commands.hgetall(key)
        );
    }

    @Override
    public String getHashField(Long instanceId, String key, String field) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.hget(key, field),
                commands -> commands.hget(key, field)
        );
    }

    @Override
    public void setHashField(Long instanceId, String key, String field, String value) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    commands.hset(key, field, value);
                    return null;
                },
                commands -> {
                    commands.hset(key, field, value);
                    return null;
                }
        );
    }

    @Override
    public Long deleteHashFields(Long instanceId, String key, List<String> fields) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.hdel(key, fields.toArray(new String[0])),
                commands -> commands.hdel(key, fields.toArray(new String[0]))
        );
    }

    @Override
    public List<String> getList(Long instanceId, String key, Long start, Long end) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.lrange(key, start, end),
                commands -> commands.lrange(key, start, end)
        );
    }

    @Override
    public Long getListLength(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.llen(key),
                commands -> commands.llen(key)
        );
    }

    @Override
    public void lpush(Long instanceId, String key, String... values) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    commands.lpush(key, values);
                    return null;
                },
                commands -> {
                    commands.lpush(key, values);
                    return null;
                }
        );
    }

    @Override
    public void rpush(Long instanceId, String key, String... values) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    commands.rpush(key, values);
                    return null;
                },
                commands -> {
                    commands.rpush(key, values);
                    return null;
                }
        );
    }

    @Override
    public Long removeListElement(Long instanceId, String key, Long count, String value) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.lrem(key, count, value),
                commands -> commands.lrem(key, count, value)
        );
    }

    @Override
    public List<String> getSetMembers(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> new ArrayList<>(commands.smembers(key)),
                commands -> new ArrayList<>(commands.smembers(key))
        );
    }

    @Override
    public Long getSetSize(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.scard(key),
                commands -> commands.scard(key)
        );
    }

    @Override
    public Long addSetMembers(Long instanceId, String key, String... members) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.sadd(key, members),
                commands -> commands.sadd(key, members)
        );
    }

    @Override
    public Long removeSetMembers(Long instanceId, String key, String... members) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.srem(key, members),
                commands -> commands.srem(key, members)
        );
    }

    @Override
    public Map<String, Double> getZSetMembersByScore(Long instanceId, String key, Double min, Double max) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    List<ScoredValue<String>> values = commands.zrangebyscoreWithScores(key, 
                            io.lettuce.core.Range.create(min, max));
                    return values.stream().collect(Collectors.toMap(
                            ScoredValue::getValue,
                            ScoredValue::getScore,
                            (a, b) -> b,
                            LinkedHashMap::new
                    ));
                },
                commands -> new LinkedHashMap<>()
        );
    }

    @Override
    public Map<String, Double> getZSetMembersByRank(Long instanceId, String key, Long start, Long end) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    List<ScoredValue<String>> values = commands.zrangeWithScores(key, start, end);
                    return values.stream().collect(Collectors.toMap(
                            ScoredValue::getValue,
                            ScoredValue::getScore,
                            (a, b) -> b,
                            LinkedHashMap::new
                    ));
                },
                commands -> {
                    List<ScoredValue<String>> values = commands.zrangeWithScores(key, start, end);
                    return values.stream().collect(Collectors.toMap(
                            ScoredValue::getValue,
                            ScoredValue::getScore,
                            (a, b) -> b,
                            LinkedHashMap::new
                    ));
                }
        );
    }

    @Override
    public Long getZSetSize(Long instanceId, String key) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.zcard(key),
                commands -> commands.zcard(key)
        );
    }

    @Override
    public Long addZSetMembers(Long instanceId, String key, Map<String, Double> members) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> {
                    Object[] args = new Object[members.size() * 2];
                    int index = 0;
                    for (Map.Entry<String, Double> entry : members.entrySet()) {
                        args[index++] = entry.getValue();
                        args[index++] = entry.getKey();
                    }
                    return commands.zadd(key, args);
                },
                commands -> {
                    Object[] args = new Object[members.size() * 2];
                    int index = 0;
                    for (Map.Entry<String, Double> entry : members.entrySet()) {
                        args[index++] = entry.getValue();
                        args[index++] = entry.getKey();
                    }
                    return commands.zadd(key, args);
                }
        );
    }

    @Override
    public Long removeZSetMembers(Long instanceId, String key, String... members) {
        RedisInstance instance = redisInstanceService.getById(instanceId);
        if (instance == null) {
            throw new BusinessException("实例不存在");
        }

        return redisCommandExecutor.executeCommand(
                instance,
                commands -> commands.zrem(key, members),
                commands -> commands.zrem(key, members)
        );
    }
}

