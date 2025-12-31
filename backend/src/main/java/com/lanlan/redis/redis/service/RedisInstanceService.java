package com.lanlan.redis.redis.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lanlan.redis.redis.entity.RedisInstance;

import java.util.Map;

/**
 * Redis实例服务接口
 *
 * @author lanlan
 */
public interface RedisInstanceService extends IService<RedisInstance> {

    /**
     * 测试连接
     */
    boolean testConnection(RedisInstance instance);

    /**
     * 测试已保存实例的连接
     */
    boolean testConnection(Long instanceId);

    /**
     * 获取实例信息
     */
    Map<String, String> getInfo(Long instanceId);

    /**
     * 获取实例信息（指定section）
     */
    Map<String, String> getInfo(Long instanceId, String section);

    /**
     * 获取实例完整信息（按section分组）
     */
    Map<String, Map<String, String>> getInstanceInfo(Long instanceId);

    /**
     * 关闭实例连接
     */
    void closeConnection(Long instanceId);
}

