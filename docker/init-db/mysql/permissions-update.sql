-- ================================================================
-- Redis云管理平台 - 完整权限数据
-- ================================================================
-- 说明：本脚本包含系统所有权限定义及管理员角色的权限分配
-- 更新时间：2025-01-01
-- ================================================================

-- 清理旧的权限数据（保留根节点和重要数据）
DELETE FROM redis_role_permission WHERE role_id = 1;
DELETE FROM redis_permission WHERE id > 100;

-- ================================================================
-- 一、系统管理模块权限 (system:)
-- ================================================================

-- 1. 用户管理
INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(101, 0, '用户管理', 'system:user', 'menu', '/system/user', 'User', 10, 0, NOW(), NOW()),
(102, 101, '用户查询', 'system:user:query', 'button', NULL, NULL, 1, 0, NOW(), NOW()),
(103, 101, '用户添加', 'system:user:add', 'button', NULL, NULL, 2, 0, NOW(), NOW()),
(104, 101, '用户编辑', 'system:user:edit', 'button', NULL, NULL, 3, 0, NOW(), NOW()),
(105, 101, '用户删除', 'system:user:delete', 'button', NULL, NULL, 4, 0, NOW(), NOW()),
(106, 101, '分配角色', 'system:user:assign', 'button', NULL, NULL, 5, 0, NOW(), NOW()),
(107, 101, '重置密码', 'system:user:resetPassword', 'button', NULL, NULL, 6, 0, NOW(), NOW());

-- 2. 角色管理
INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(111, 0, '角色管理', 'system:role', 'menu', '/system/role', 'Grid', 20, 0, NOW(), NOW()),
(112, 111, '角色查询', 'system:role:query', 'button', NULL, NULL, 1, 0, NOW(), NOW()),
(113, 111, '角色添加', 'system:role:add', 'button', NULL, NULL, 2, 0, NOW(), NOW()),
(114, 111, '角色编辑', 'system:role:edit', 'button', NULL, NULL, 3, 0, NOW(), NOW()),
(115, 111, '角色删除', 'system:role:delete', 'button', NULL, NULL, 4, 0, NOW(), NOW()),
(116, 111, '分配权限', 'system:role:assign', 'button', NULL, NULL, 5, 0, NOW(), NOW());

-- 3. 权限管理
INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(121, 0, '权限管理', 'system:permission', 'menu', '/system/permission', 'Key', 30, 0, NOW(), NOW()),
(122, 121, '权限查询', 'system:permission:query', 'button', NULL, NULL, 1, 0, NOW(), NOW()),
(123, 121, '权限添加', 'system:permission:add', 'button', NULL, NULL, 2, 0, NOW(), NOW()),
(124, 121, '权限编辑', 'system:permission:edit', 'button', NULL, NULL, 3, 0, NOW(), NOW()),
(125, 121, '权限删除', 'system:permission:delete', 'button', NULL, NULL, 4, 0, NOW(), NOW());

-- 4. 操作日志
INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(131, 0, '操作日志', 'system:log', 'menu', '/system/log', 'Document', 40, 0, NOW(), NOW()),
(132, 131, '日志查询', 'system:log:query', 'button', NULL, NULL, 1, 0, NOW(), NOW());

-- ================================================================
-- 二、Redis实例管理权限 (redis:instance:)
-- ================================================================

INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(201, 0, 'Redis实例管理', 'redis:instance', 'menu', '/redis/instance', 'Connection', 100, 0, NOW(), NOW()),
(202, 201, '实例查询', 'redis:instance:query', 'button', NULL, NULL, 1, 0, NOW(), NOW()),
(203, 201, '实例添加', 'redis:instance:add', 'button', NULL, NULL, 2, 0, NOW(), NOW()),
(204, 201, '实例编辑', 'redis:instance:edit', 'button', NULL, NULL, 3, 0, NOW(), NOW()),
(205, 201, '实例删除', 'redis:instance:delete', 'button', NULL, NULL, 4, 0, NOW(), NOW()),
(206, 201, '连接测试', 'redis:instance:test', 'button', NULL, NULL, 5, 0, NOW(), NOW());

-- ================================================================
-- 三、Redis集群管理权限 (redis:cluster:)
-- ================================================================

INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(301, 0, 'Redis集群管理', 'redis:cluster', 'menu', '/redis/cluster', 'Setting', 110, 0, NOW(), NOW()),
(302, 301, '集群查询', 'redis:cluster:query', 'button', NULL, NULL, 1, 0, NOW(), NOW());

-- ================================================================
-- 四、Redis数据管理权限 (redis:data:)
-- ================================================================

INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(401, 0, 'Redis数据管理', 'redis:data', 'menu', '/redis/data', 'Document', 120, 0, NOW(), NOW()),
(402, 401, '数据查询', 'redis:data:query', 'button', NULL, NULL, 1, 0, NOW(), NOW()),
(403, 401, '数据编辑', 'redis:data:edit', 'button', NULL, NULL, 2, 0, NOW(), NOW()),
(404, 401, '数据删除', 'redis:data:delete', 'button', NULL, NULL, 3, 0, NOW(), NOW()),
(405, 401, '数据导出', 'redis:data:export', 'button', NULL, NULL, 4, 0, NOW(), NOW()),
(406, 401, '数据导入', 'redis:data:import', 'button', NULL, NULL, 5, 0, NOW(), NOW()),
(407, 401, '数据备份', 'redis:data:backup', 'button', NULL, NULL, 6, 0, NOW(), NOW());

-- ================================================================
-- 五、Redis监控权限 (redis:monitor:)
-- ================================================================

INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(501, 0, 'Redis监控', 'redis:monitor', 'menu', '/redis/monitor', 'Monitor', 130, 0, NOW(), NOW()),
(502, 501, '监控查询', 'redis:monitor:query', 'button', NULL, NULL, 1, 0, NOW(), NOW()),
(503, 501, '监控编辑', 'redis:monitor:edit', 'button', NULL, NULL, 2, 0, NOW(), NOW()),
(504, 501, '监控删除', 'redis:monitor:delete', 'button', NULL, NULL, 3, 0, NOW(), NOW());

-- ================================================================
-- 六、Redis告警权限 (redis:alert:)
-- ================================================================

INSERT INTO redis_permission (id, parent_id, name, code, type, path, icon, sort, deleted, create_time, update_time) VALUES
(601, 0, 'Redis告警管理', 'redis:alert', 'menu', '/redis/alert', 'Bell', 140, 0, NOW(), NOW()),
(602, 601, '告警查询', 'redis:alert:query', 'button', NULL, NULL, 1, 0, NOW(), NOW()),
(603, 601, '告警添加', 'redis:alert:add', 'button', NULL, NULL, 2, 0, NOW(), NOW()),
(604, 601, '告警编辑', 'redis:alert:edit', 'button', NULL, NULL, 3, 0, NOW(), NOW()),
(605, 601, '告警删除', 'redis:alert:delete', 'button', NULL, NULL, 4, 0, NOW(), NOW());

-- ================================================================
-- 为管理员角色分配所有权限
-- ================================================================

-- 系统管理模块权限
INSERT INTO redis_role_permission (role_id, permission_id) VALUES
-- 用户管理
(1, 101), (1, 102), (1, 103), (1, 104), (1, 105), (1, 106), (1, 107),
-- 角色管理
(1, 111), (1, 112), (1, 113), (1, 114), (1, 115), (1, 116),
-- 权限管理
(1, 121), (1, 122), (1, 123), (1, 124), (1, 125),
-- 操作日志
(1, 131), (1, 132);

-- Redis实例管理权限
INSERT INTO redis_role_permission (role_id, permission_id) VALUES
(1, 201), (1, 202), (1, 203), (1, 204), (1, 205), (1, 206);

-- Redis集群管理权限
INSERT INTO redis_role_permission (role_id, permission_id) VALUES
(1, 301), (1, 302);

-- Redis数据管理权限
INSERT INTO redis_role_permission (role_id, permission_id) VALUES
(1, 401), (1, 402), (1, 403), (1, 404), (1, 405), (1, 406), (1, 407);

-- Redis监控权限
INSERT INTO redis_role_permission (role_id, permission_id) VALUES
(1, 501), (1, 502), (1, 503), (1, 504);

-- Redis告警权限
INSERT INTO redis_role_permission (role_id, permission_id) VALUES
(1, 601), (1, 602), (1, 603), (1, 604), (1, 605);

-- ================================================================
-- 验证数据
-- ================================================================

-- 查看管理员拥有的权限总数
SELECT COUNT(*) AS '管理员权限数量' FROM redis_role_permission WHERE role_id = 1;

-- 查看所有权限列表
SELECT 
    p.id,
    p.name AS '权限名称',
    p.code AS '权限编码',
    p.type AS '类型',
    CASE 
        WHEN p.parent_id = 0 THEN '顶级菜单'
        ELSE (SELECT name FROM redis_permission WHERE id = p.parent_id)
    END AS '父权限'
FROM redis_permission p
WHERE p.deleted = 0 AND p.id >= 100
ORDER BY p.id;

COMMIT;

