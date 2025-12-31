package com.lanlan.redis.data.service;

import com.lanlan.redis.data.dto.KeyInfoResponse;
import com.lanlan.redis.data.dto.KeyTreeNode;
import com.lanlan.redis.data.dto.KeyValueResponse;

import java.util.List;
import java.util.Map;

/**
 * Redis数据服务接口
 *
 * @author lanlan
 */
public interface RedisDataService {

    /**
     * 扫描Key
     */
    Map<String, Object> scanKeys(Long instanceId, String pattern, String cursor, Integer count);

    /**
     * 获取Key树形结构
     */
    List<KeyTreeNode> getKeyTree(Long instanceId, String pattern, String separator);

    /**
     * 获取Key信息
     */
    KeyInfoResponse getKeyInfo(Long instanceId, String key);

    /**
     * 获取Key值
     */
    KeyValueResponse getKeyValue(Long instanceId, String key);

    /**
     * 删除Key
     */
    Long deleteKeys(Long instanceId, List<String> keys);

    /**
     * 重命名Key
     */
    void renameKey(Long instanceId, String oldKey, String newKey);

    /**
     * 设置TTL
     */
    void setExpire(Long instanceId, String key, Long seconds);

    /**
     * 移除TTL
     */
    void persist(Long instanceId, String key);

    // ========== String类型操作 ==========

    /**
     * 获取String值
     */
    String getString(Long instanceId, String key);

    /**
     * 设置String值
     */
    void setString(Long instanceId, String key, String value, Long ttl);

    // ========== Hash类型操作 ==========

    /**
     * 获取Hash所有字段
     */
    Map<String, String> getHashAll(Long instanceId, String key);

    /**
     * 获取Hash字段值
     */
    String getHashField(Long instanceId, String key, String field);

    /**
     * 设置Hash字段
     */
    void setHashField(Long instanceId, String key, String field, String value);

    /**
     * 删除Hash字段
     */
    Long deleteHashFields(Long instanceId, String key, List<String> fields);

    // ========== List类型操作 ==========

    /**
     * 获取List元素
     */
    List<String> getList(Long instanceId, String key, Long start, Long end);

    /**
     * 获取List长度
     */
    Long getListLength(Long instanceId, String key);

    /**
     * 从左侧插入元素
     */
    void lpush(Long instanceId, String key, String... values);

    /**
     * 从右侧插入元素
     */
    void rpush(Long instanceId, String key, String... values);

    /**
     * 移除List元素
     */
    Long removeListElement(Long instanceId, String key, Long count, String value);

    // ========== Set类型操作 ==========

    /**
     * 获取Set成员
     */
    List<String> getSetMembers(Long instanceId, String key);

    /**
     * 获取Set大小
     */
    Long getSetSize(Long instanceId, String key);

    /**
     * 添加Set成员
     */
    Long addSetMembers(Long instanceId, String key, String... members);

    /**
     * 移除Set成员
     */
    Long removeSetMembers(Long instanceId, String key, String... members);

    // ========== ZSet类型操作 ==========

    /**
     * 获取ZSet成员（按分数范围）
     */
    Map<String, Double> getZSetMembersByScore(Long instanceId, String key, Double min, Double max);

    /**
     * 获取ZSet成员（按排名范围）
     */
    Map<String, Double> getZSetMembersByRank(Long instanceId, String key, Long start, Long end);

    /**
     * 获取ZSet大小
     */
    Long getZSetSize(Long instanceId, String key);

    /**
     * 添加ZSet成员
     */
    Long addZSetMembers(Long instanceId, String key, Map<String, Double> members);

    /**
     * 移除ZSet成员
     */
    Long removeZSetMembers(Long instanceId, String key, String... members);
}

