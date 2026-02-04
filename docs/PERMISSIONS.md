# Redis云管理平台 - 权限清单

## 📋 权限说明

本文档列出了系统中所有的权限点，用于权限管理和角色分配。

---

## 🔐 一、系统管理模块 (system:)

### 1.1 用户管理 (system:user)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `system:user` | 用户管理 | 用户管理菜单入口 | menu |
| `system:user:query` | 用户查询 | 查询用户列表、用户详情 | button |
| `system:user:add` | 用户添加 | 创建新用户 | button |
| `system:user:edit` | 用户编辑 | 编辑用户信息、修改密码 | button |
| `system:user:delete` | 用户删除 | 删除用户 | button |
| `system:user:assign` | 分配角色 | 为用户分配角色 | button |
| `system:user:resetPassword` | 重置密码 | 管理员重置用户密码 | button |

**使用场景：**
- 用户列表查看和搜索
- 新增/编辑/删除用户
- 用户角色分配
- 密码重置操作

---

### 1.2 角色管理 (system:role)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `system:role` | 角色管理 | 角色管理菜单入口 | menu |
| `system:role:query` | 角色查询 | 查询角色列表、角色详情 | button |
| `system:role:add` | 角色添加 | 创建新角色 | button |
| `system:role:edit` | 角色编辑 | 编辑角色信息 | button |
| `system:role:delete` | 角色删除 | 删除角色 | button |
| `system:role:assign` | 分配权限 | 为角色分配权限 | button |

**使用场景：**
- 角色列表查看和搜索
- 新增/编辑/删除角色
- 角色权限分配

---

### 1.3 权限管理 (system:permission)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `system:permission` | 权限管理 | 权限管理菜单入口 | menu |
| `system:permission:query` | 权限查询 | 查询权限树、权限详情 | button |
| `system:permission:add` | 权限添加 | 创建新权限 | button |
| `system:permission:edit` | 权限编辑 | 编辑权限信息 | button |
| `system:permission:delete` | 权限删除 | 删除权限 | button |

**使用场景：**
- 权限树查看
- 新增/编辑/删除权限节点

---

### 1.4 操作日志 (system:log)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `system:log` | 操作日志 | 操作日志菜单入口 | menu |
| `system:log:query` | 日志查询 | 查询操作日志 | button |

**使用场景：**
- 查看系统操作日志
- 审计用户操作行为

---

## 🔧 二、Redis实例管理 (redis:instance)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `redis:instance` | Redis实例管理 | 实例管理菜单入口 | menu |
| `redis:instance:query` | 实例查询 | 查询实例列表、实例详情、实例信息 | button |
| `redis:instance:add` | 实例添加 | 添加新的Redis实例 | button |
| `redis:instance:edit` | 实例编辑 | 编辑实例配置 | button |
| `redis:instance:delete` | 实例删除 | 删除Redis实例 | button |
| `redis:instance:test` | 连接测试 | 测试Redis实例连接 | button |

**使用场景：**
- Redis实例的增删改查
- 实例连接测试
- 查看实例INFO信息

---

## 🌐 三、Redis集群管理 (redis:cluster)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `redis:cluster` | Redis集群管理 | 集群管理菜单入口 | menu |
| `redis:cluster:query` | 集群查询 | 查询集群拓扑、节点信息 | button |

**使用场景：**
- 查看Redis集群拓扑结构
- 查看集群节点状态
- 查看槽位分布

---

## 📊 四、Redis数据管理 (redis:data)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `redis:data` | Redis数据管理 | 数据管理菜单入口 | menu |
| `redis:data:query` | 数据查询 | 查询Key、获取Key值、树形展示 | button |
| `redis:data:edit` | 数据编辑 | 设置Key值、重命名Key、设置TTL | button |
| `redis:data:delete` | 数据删除 | 删除Key、删除Hash字段等 | button |
| `redis:data:export` | 数据导出 | 导出Redis数据 | button |
| `redis:data:import` | 数据导入 | 导入Redis数据 | button |
| `redis:data:backup` | 数据备份 | 备份Redis数据(RDB) | button |

**使用场景：**
- Key浏览和搜索
- 多种数据类型的CRUD操作
  - String: GET/SET
  - Hash: HGETALL/HSET/HDEL
  - List: LRANGE/LPUSH/RPUSH
  - Set: SMEMBERS/SADD/SREM
  - ZSet: ZRANGE/ZADD/ZREM
- 数据导入/导出/备份

---

## 📈 五、Redis监控 (redis:monitor)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `redis:monitor` | Redis监控 | 监控菜单入口 | menu |
| `redis:monitor:query` | 监控查询 | 查看实时监控、历史数据、慢日志 | button |
| `redis:monitor:edit` | 监控编辑 | 清空监控数据、清空慢日志 | button |
| `redis:monitor:delete` | 监控删除 | 删除监控数据 | button |

**使用场景：**
- 查看实时性能指标
- 查看历史监控数据
- 慢查询日志分析
- 清空监控历史数据

---

## 🔔 六、Redis告警管理 (redis:alert)

| 权限编码 | 权限名称 | 说明 | 类型 |
|---------|---------|------|------|
| `redis:alert` | Redis告警管理 | 告警管理菜单入口 | menu |
| `redis:alert:query` | 告警查询 | 查询告警规则、告警记录 | button |
| `redis:alert:add` | 告警添加 | 创建告警规则 | button |
| `redis:alert:edit` | 告警编辑 | 编辑告警规则、解决告警、测试告警 | button |
| `redis:alert:delete` | 告警删除 | 删除告警规则 | button |

**使用场景：**
- 告警规则配置
- 告警记录查看
- 手动解决告警
- 测试告警规则

---

## 🎯 权限分配建议

### 超级管理员 (Administrator)
拥有所有权限，适用于系统管理员。

**权限清单：** 所有 `system:*`、`redis:*` 权限

---

### Redis运维人员 (Redis Operator)
负责Redis实例的日常运维和数据管理。

**建议权限：**
- ✅ `redis:instance:*` - 实例管理（全部）
- ✅ `redis:cluster:query` - 集群查看
- ✅ `redis:data:*` - 数据管理（全部）
- ✅ `redis:monitor:query` - 监控查看
- ✅ `redis:monitor:edit` - 监控编辑
- ✅ `redis:alert:query` - 告警查看
- ✅ `redis:alert:edit` - 告警处理
- ❌ `system:*` - 系统管理（无权限）

---

### Redis只读用户 (Redis Viewer)
只能查看Redis相关信息，不能修改。

**建议权限：**
- ✅ `redis:instance:query` - 实例查询
- ✅ `redis:cluster:query` - 集群查询
- ✅ `redis:data:query` - 数据查询
- ✅ `redis:monitor:query` - 监控查询
- ✅ `redis:alert:query` - 告警查询
- ❌ 所有编辑、删除、添加权限

---

### 系统管理员 (System Admin)
负责用户、角色、权限的管理。

**建议权限：**
- ✅ `system:user:*` - 用户管理（全部）
- ✅ `system:role:*` - 角色管理（全部）
- ✅ `system:permission:*` - 权限管理（全部）
- ✅ `system:log:query` - 日志查询
- ❌ `redis:*` - Redis管理（无权限或只读）

---

## 📝 权限命名规范

权限编码采用分层命名，格式为：`模块:子模块:操作`

### 模块分类
- `system` - 系统管理模块
- `redis` - Redis管理模块

### 子模块示例
- `user` - 用户管理
- `role` - 角色管理
- `permission` - 权限管理
- `instance` - 实例管理
- `data` - 数据管理
- `monitor` - 监控管理
- `alert` - 告警管理

### 操作类型
- `query` - 查询操作
- `add` - 添加操作
- `edit` - 编辑操作
- `delete` - 删除操作
- `assign` - 分配操作
- `export` - 导出操作
- `import` - 导入操作
- `backup` - 备份操作
- `test` - 测试操作

---

## 🔄 权限更新说明

### 如何添加新权限？

1. **在代码中使用**
```java
@PreAuthorize("hasAuthority('新权限编码')")
public Result<?> newMethod() {
    // ...
}
```

2. **更新权限SQL**
在 `permissions-update.sql` 中添加对应的INSERT语句

3. **更新本文档**
在对应模块中添加权限说明

4. **分配给管理员角色**
在 `sys_role_permission` 表中为角色ID=1添加新权限

---

## 📊 权限统计

| 模块 | 菜单权限 | 按钮权限 | 小计 |
|------|---------|---------|------|
| 系统管理 | 4 | 19 | 23 |
| Redis实例 | 1 | 5 | 6 |
| Redis集群 | 1 | 1 | 2 |
| Redis数据 | 1 | 6 | 7 |
| Redis监控 | 1 | 3 | 4 |
| Redis告警 | 1 | 4 | 5 |
| **总计** | **9** | **38** | **47** |

---

## 🛠️ 使用SQL脚本

### 初始化权限
```bash
mysql -u root -p redis_manager < docker/init-db/mysql/permissions-update.sql
```

### 验证权限
```sql
-- 查看管理员权限数量
SELECT COUNT(*) FROM sys_role_permission WHERE role_id = 1;

-- 查看所有权限
SELECT * FROM sys_permission WHERE deleted = 0 ORDER BY id;
```

---

## 📞 相关文档

- [部署文档](../DEPLOY.md)
- [API文档](../README.md#api文档)
- [数据库设计](../docker/init-db/mysql/init.sql)

---

**最后更新时间：** 2025-01-01  
**维护人员：** lanlanxiaoxin

