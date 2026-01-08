-- Redis Manager 数据库初始化脚本（MySQL）

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 系统用户表
-- ----------------------------
DROP TABLE IF EXISTS `redis_user`;
CREATE TABLE `redis_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `status` tinyint DEFAULT '0' COMMENT '用户状态（0正常 1禁用）',
  `datasource_type` varchar(20) DEFAULT 'mysql' COMMENT '数据源类型',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建者',
  `update_by` bigint DEFAULT NULL COMMENT '更新者',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ----------------------------
-- 系统角色表
-- ----------------------------
DROP TABLE IF EXISTS `redis_role`;
CREATE TABLE `redis_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `code` varchar(50) NOT NULL COMMENT '角色编码',
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `description` varchar(255) DEFAULT NULL COMMENT '角色描述',
  `sort` int DEFAULT '0' COMMENT '排序',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建者',
  `update_by` bigint DEFAULT NULL COMMENT '更新者',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- ----------------------------
-- 系统权限表
-- ----------------------------
DROP TABLE IF EXISTS `redis_permission`;
CREATE TABLE `redis_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `parent_id` bigint DEFAULT '0' COMMENT '父权限ID',
  `code` varchar(100) NOT NULL COMMENT '权限编码',
  `name` varchar(50) NOT NULL COMMENT '权限名称',
  `type` varchar(20) DEFAULT 'menu' COMMENT '权限类型（menu菜单 button按钮）',
  `path` varchar(255) DEFAULT NULL COMMENT '路由路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '图标',
  `sort` int DEFAULT '0' COMMENT '排序',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限表';

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS `redis_user_role`;
CREATE TABLE `redis_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ----------------------------
-- 角色权限关联表
-- ----------------------------
DROP TABLE IF EXISTS `redis_role_permission`;
CREATE TABLE `redis_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ----------------------------
-- Redis实例表
-- ----------------------------
DROP TABLE IF EXISTS `redis_instance`;
CREATE TABLE `redis_instance` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '实例ID',
  `name` varchar(100) NOT NULL COMMENT '实例名称',
  `connection_type` varchar(20) NOT NULL COMMENT '连接类型（standalone/sentinel/cluster）',
  `host` varchar(255) NOT NULL COMMENT '主机地址',
  `port` int NOT NULL COMMENT '端口',
  `password` varchar(255) DEFAULT NULL COMMENT '密码',
  `database` int DEFAULT '0' COMMENT '数据库索引',
  `master_name` varchar(100) DEFAULT NULL COMMENT '哨兵主节点名称',
  `sentinel_nodes` text DEFAULT NULL COMMENT '哨兵节点列表',
  `cluster_nodes` text DEFAULT NULL COMMENT '集群节点列表',
  `connection_timeout` int DEFAULT '5000' COMMENT '连接超时时间（毫秒）',
  `read_timeout` int DEFAULT '3000' COMMENT '读取超时时间（毫秒）',
  `ssl_enabled` tinyint DEFAULT '0' COMMENT '是否启用SSL',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `status` tinyint DEFAULT '0' COMMENT '状态（0正常 1禁用）',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建者',
  `update_by` bigint DEFAULT NULL COMMENT '更新者',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Redis实例表';

-- ----------------------------
-- 操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `operation` varchar(100) DEFAULT NULL COMMENT '操作',
  `method` varchar(200) DEFAULT NULL COMMENT '方法名',
  `params` text DEFAULT NULL COMMENT '请求参数',
  `result` text DEFAULT NULL COMMENT '返回结果',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 插入管理员用户（密码：admin123）
INSERT INTO `redis_user` (`id`, `username`, `password`, `nickname`, `status`, `datasource_type`) 
VALUES (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOyTfmqZAqkGBjc6i', '管理员', 0, 'mysql');

-- 插入管理员角色
INSERT INTO `redis_role` (`id`, `code`, `name`, `description`, `sort`) 
VALUES (1, 'ROLE_SUPER_ADMIN', '超级管理员', '拥有所有权限', 0);

-- 插入权限
INSERT INTO `redis_permission` (`id`, `parent_id`, `code`, `name`, `type`, `path`, `icon`, `sort`) VALUES
(1, 0, 'system', '系统管理', 'menu', '/system', 'Setting', 1),
(2, 1, 'system:user:query', '用户查询', 'button', NULL, NULL, 1),
(3, 1, 'system:user:add', '用户新增', 'button', NULL, NULL, 2),
(4, 1, 'system:user:edit', '用户编辑', 'button', NULL, NULL, 3),
(5, 1, 'system:user:delete', '用户删除', 'button', NULL, NULL, 4),
(6, 1, 'system:user:assign', '用户分配角色', 'button', NULL, NULL, 5),
(7, 1, 'system:role:query', '角色查询', 'button', NULL, NULL, 6),
(8, 1, 'system:role:add', '角色新增', 'button', NULL, NULL, 7),
(9, 1, 'system:role:edit', '角色编辑', 'button', NULL, NULL, 8),
(10, 1, 'system:role:delete', '角色删除', 'button', NULL, NULL, 9),
(11, 1, 'system:role:assign', '角色分配权限', 'button', NULL, NULL, 10),
(12, 1, 'system:permission:query', '权限查询', 'button', NULL, NULL, 11),
(13, 1, 'system:permission:add', '权限新增', 'button', NULL, NULL, 12),
(14, 1, 'system:permission:edit', '权限编辑', 'button', NULL, NULL, 13),
(15, 1, 'system:permission:delete', '权限删除', 'button', NULL, NULL, 14),
(16, 1, 'system:log:query', '日志查询', 'button', NULL, NULL, 15),
(20, 0, 'redis', 'Redis管理', 'menu', '/redis', 'Connection', 2),
(21, 20, 'redis:instance:query', '实例查询', 'button', NULL, NULL, 1),
(22, 20, 'redis:instance:add', '实例新增', 'button', NULL, NULL, 2),
(23, 20, 'redis:instance:edit', '实例编辑', 'button', NULL, NULL, 3),
(24, 20, 'redis:instance:delete', '实例删除', 'button', NULL, NULL, 4),
(25, 20, 'redis:instance:test', '实例测试', 'button', NULL, NULL, 5),
(26, 20, 'redis:data:query', '数据查询', 'button', NULL, NULL, 6),
(27, 20, 'redis:data:edit', '数据编辑', 'button', NULL, NULL, 7),
(28, 20, 'redis:data:delete', '数据删除', 'button', NULL, NULL, 8);

-- 关联用户和角色
INSERT INTO `redis_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 关联角色和权限
INSERT INTO `redis_role_permission` (`role_id`, `permission_id`) 
SELECT 1, id FROM `redis_permission`;

-- ----------------------------
-- 监控指标表
-- ----------------------------
DROP TABLE IF EXISTS `monitor_metrics`;
CREATE TABLE `monitor_metrics` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `instance_id` bigint NOT NULL COMMENT '实例ID',
  `metric_type` varchar(50) NOT NULL COMMENT '指标类型',
  `metric_name` varchar(100) NOT NULL COMMENT '指标名称',
  `metric_value` varchar(255) DEFAULT NULL COMMENT '指标值',
  `collect_time` datetime NOT NULL COMMENT '采集时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_instance_time` (`instance_id`, `collect_time`),
  KEY `idx_metric_type` (`metric_type`, `metric_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='监控指标表';

-- ----------------------------
-- 告警规则表
-- ----------------------------
DROP TABLE IF EXISTS `alert_rule`;
CREATE TABLE `alert_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `name` varchar(100) NOT NULL COMMENT '规则名称',
  `instance_id` bigint DEFAULT NULL COMMENT '实例ID（null表示全局规则）',
  `metric_type` varchar(50) NOT NULL COMMENT '指标类型',
  `metric_name` varchar(100) NOT NULL COMMENT '指标名称',
  `condition_type` varchar(20) NOT NULL COMMENT '条件类型（gt大于/lt小于/gte大于等于/lte小于等于/eq等于/neq不等于）',
  `threshold_value` varchar(100) NOT NULL COMMENT '阈值',
  `duration` int DEFAULT '60' COMMENT '持续时间（秒）',
  `severity` varchar(20) DEFAULT 'warning' COMMENT '严重级别（info/warning/error/critical）',
  `enabled` tinyint DEFAULT '1' COMMENT '是否启用（0禁用 1启用）',
  `notification_channels` varchar(500) DEFAULT NULL COMMENT '通知渠道（email,dingtalk,wechat等，逗号分隔）',
  `description` varchar(500) DEFAULT NULL COMMENT '规则描述',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除 1已删除）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint DEFAULT NULL COMMENT '创建者',
  `update_by` bigint DEFAULT NULL COMMENT '更新者',
  PRIMARY KEY (`id`),
  KEY `idx_instance_enabled` (`instance_id`, `enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警规则表';

-- ----------------------------
-- 告警记录表
-- ----------------------------
DROP TABLE IF EXISTS `alert_record`;
CREATE TABLE `alert_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `rule_id` bigint NOT NULL COMMENT '规则ID',
  `instance_id` bigint NOT NULL COMMENT '实例ID',
  `metric_name` varchar(100) NOT NULL COMMENT '指标名称',
  `metric_value` varchar(255) NOT NULL COMMENT '指标值',
  `threshold_value` varchar(100) NOT NULL COMMENT '阈值',
  `severity` varchar(20) DEFAULT 'warning' COMMENT '严重级别',
  `status` varchar(20) DEFAULT 'firing' COMMENT '状态（firing触发中/resolved已解决）',
  `message` text COMMENT '告警消息',
  `fired_at` datetime NOT NULL COMMENT '触发时间',
  `resolved_at` datetime DEFAULT NULL COMMENT '解决时间',
  `notification_sent` tinyint DEFAULT '0' COMMENT '是否已发送通知（0未发送 1已发送）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_rule_status` (`rule_id`, `status`),
  KEY `idx_instance_fired` (`instance_id`, `fired_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='告警记录表';

-- ----------------------------
-- 慢查询日志表
-- ----------------------------
DROP TABLE IF EXISTS `slowlog_record`;
CREATE TABLE `slowlog_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `instance_id` bigint NOT NULL COMMENT '实例ID',
  `slowlog_id` bigint NOT NULL COMMENT 'Redis慢查询ID',
  `command` text NOT NULL COMMENT '执行的命令',
  `execution_time` bigint NOT NULL COMMENT '执行时间（微秒）',
  `occurred_at` datetime NOT NULL COMMENT '发生时间',
  `client_addr` varchar(100) DEFAULT NULL COMMENT '客户端地址',
  `client_name` varchar(100) DEFAULT NULL COMMENT '客户端名称',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_instance_slowlog` (`instance_id`, `slowlog_id`),
  KEY `idx_instance_time` (`instance_id`, `occurred_at`),
  KEY `idx_execution_time` (`execution_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='慢查询日志表';

SET FOREIGN_KEY_CHECKS = 1;

