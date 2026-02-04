# 📚 Redis云管理平台 - 文档中心

欢迎来到Redis云管理平台的文档中心！

---

## 📖 文档导航

### 🔐 权限管理文档

| 文档名称 | 说明 | 适用人群 |
|---------|------|---------|
| [完整权限清单](PERMISSIONS.md) | 系统所有权限的详细说明、使用场景、权限分配建议 | 系统管理员、开发人员 |
| [快速参考表](PERMISSIONS-QUICK-REFERENCE.md) | 所有权限的树形展示和快速查询表 | 运维人员、系统管理员 |
| [权限更新指南](PERMISSIONS-UPDATE-GUIDE.md) | 如何更新权限、验证权限、常见问题 | 系统管理员、DBA |

### 🚀 部署文档

| 文档名称 | 说明 | 适用人群 |
|---------|------|---------|
| [部署指南](../DEPLOY.md) | Docker Compose和独立部署的详细步骤 | 运维人员、系统管理员 |
| [快速开始](../README.md#快速开始) | 快速部署和运行系统 | 所有用户 |

### 💻 开发文档

| 文档名称 | 说明 | 适用人群 |
|---------|------|---------|
| [项目计划](../Redis云.plan.md) | 项目整体架构、技术栈、开发顺序 | 开发人员、架构师 |
| [项目README](../README.md) | 项目概述、功能特性、技术栈 | 所有用户 |
| [API接口文档](../README.md#api接口) | 后端API接口说明 | 开发人员、前端工程师 |

---

## 🔍 快速查找

### 我想知道...

#### 如何安装部署？
👉 [部署指南](../DEPLOY.md)

#### 系统有哪些权限？
👉 [完整权限清单](PERMISSIONS.md)  
👉 [快速参考表](PERMISSIONS-QUICK-REFERENCE.md)

#### 如何更新权限数据？
👉 [权限更新指南](PERMISSIONS-UPDATE-GUIDE.md)

#### 如何为用户分配权限？
👉 [权限更新指南 - Q3](PERMISSIONS-UPDATE-GUIDE.md#q3-如何为其他角色分配权限)

#### 如何添加自定义权限？
👉 [权限更新指南 - Q4](PERMISSIONS-UPDATE-GUIDE.md#q4-如何添加自定义权限)

#### 系统的技术架构是什么？
👉 [项目计划](../Redis云.plan.md)

#### 如何进行二次开发？
👉 [项目计划](../Redis云.plan.md)  
👉 [项目README](../README.md)

---

## 📊 权限统计概览

| 模块 | 权限数量 | 说明 |
|------|---------|------|
| 系统管理 | 23个 | 用户、角色、权限、日志 |
| Redis实例 | 6个 | 实例管理 |
| Redis集群 | 2个 | 集群管理 |
| Redis数据 | 7个 | 数据操作 |
| Redis监控 | 4个 | 监控管理 |
| Redis告警 | 5个 | 告警管理 |
| **总计** | **47个** | 9个菜单 + 38个按钮 |

---

## 🎯 常用角色权限配置

### 超级管理员
✅ 所有权限（47个）

### Redis运维人员
✅ redis:instance:* + redis:cluster:query + redis:data:* + redis:monitor:* + redis:alert:*  
共计：23个权限

### Redis只读用户
✅ redis:instance:query + redis:cluster:query + redis:data:query + redis:monitor:query + redis:alert:query  
共计：5个权限

### 系统管理员
✅ system:user:* + system:role:* + system:permission:* + system:log:query  
共计：19个权限

---

## 📞 获取帮助

### 遇到问题？

1. **查看文档**：先查看相关文档，大部分问题都有解答
2. **常见问题**：查看[权限更新指南 - 常见问题](PERMISSIONS-UPDATE-GUIDE.md#常见问题)
3. **提交Issue**：在GitHub上提交Issue反馈问题
4. **联系作者**：通过邮箱联系项目维护者

### 文档反馈

如果您发现文档有错误或不清楚的地方，欢迎：
- 提交Pull Request改进文档
- 提交Issue反馈问题
- 联系项目维护者

---

## 🔄 文档更新记录

### 2025-01-01
- ✅ 新增完整权限清单文档
- ✅ 新增权限快速参考表
- ✅ 新增权限更新指南
- ✅ 新增文档中心索引
- ✅ 生成权限更新SQL脚本

---

## 📝 文档约定

### 标记说明

| 标记 | 含义 |
|------|------|
| ✅ | 已完成/已支持 |
| ⏳ | 进行中/计划中 |
| ❌ | 未支持/不推荐 |
| 👉 | 请查看/跳转到 |
| ⚠️ | 注意/警告 |
| 💡 | 提示/技巧 |

### 权限编码格式

```
模块:子模块:操作
例如: system:user:query
      ------  ----  -----
        |      |      └─ 操作类型
        |      └──────── 子模块
        └─────────────── 模块
```

---

**最后更新：** 2025-01-01  
**维护者：** lanlanxiaoxin 
**项目地址：** [lanlan-redis-manager](https://gitee.com/lanlanxiaoxin/lanlan-redis-manager)

