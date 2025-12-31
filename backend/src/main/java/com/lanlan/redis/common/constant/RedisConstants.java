package com.lanlan.redis.common.constant;

/**
 * Redis相关常量
 *
 * @author lanlan
 */
public interface RedisConstants {

    /**
     * Redis连接类型
     */
    interface ConnectionType {
        String STANDALONE = "standalone";
        String SENTINEL = "sentinel";
        String CLUSTER = "cluster";
    }

    /**
     * Redis数据类型
     */
    interface DataType {
        String STRING = "string";
        String HASH = "hash";
        String LIST = "list";
        String SET = "set";
        String ZSET = "zset";
        String STREAM = "stream";
    }

    /**
     * Redis命令
     */
    interface Command {
        String INFO = "INFO";
        String SLOWLOG = "SLOWLOG";
        String CLIENT_LIST = "CLIENT LIST";
        String CONFIG_GET = "CONFIG GET";
        String CONFIG_SET = "CONFIG SET";
        String CLUSTER_INFO = "CLUSTER INFO";
        String CLUSTER_NODES = "CLUSTER NODES";
    }
}

