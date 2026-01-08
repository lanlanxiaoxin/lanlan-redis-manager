package com.lanlan.redis.redis.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Redis实例实体
 *
 * @author lanlan
 */
@Data
@TableName("redis_instance")
public class RedisInstance implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 实例ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 实例名称
     */
    private String name;

    /**
     * 连接类型（standalone/sentinel/cluster）
     */
    private String connectionType;

    /**
     * 主机地址
     */
    private String host;

    /**
     * 端口
     */
    private Integer port;

    /**
     * 密码
     */
    private String password;

    /**
     * 数据库索引（仅standalone和sentinel）
     * mysql ： `database`
     * 人大金仓： database
     */
//    @TableField("database")//
    @TableField("`database`")
    private Integer database;

    /**
     * 哨兵主节点名称（仅sentinel）
     */
    private String masterName;

    /**
     * 哨兵节点列表（仅sentinel，逗号分隔）
     */
    private String sentinelNodes;

    /**
     * 集群节点列表（仅cluster，逗号分隔）
     */
    private String clusterNodes;

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout;

    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout;

    /**
     * 是否启用SSL
     */
    private Boolean sslEnabled;

    /**
     * 描述
     */
    private String description;

    /**
     * 状态（0正常 1禁用）
     */
    private Integer status;

    /**
     * 删除标志（0未删除 1已删除）
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建者
     */
    private Long createBy;

    /**
     * 更新者
     */
    private Long updateBy;
}

