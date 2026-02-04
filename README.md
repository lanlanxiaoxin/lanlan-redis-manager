# Redis云管理平台

一个基于SpringBoot + Vue3的Redis云管理平台，支持集群监控、管理、数据操作等功能。

## 功能特性

### 核心功能
- ✅ **多实例管理**：支持单机、哨兵、集群三种Redis架构
- ✅ **连接管理**：实例连接配置、测试、信息查看
- ✅ **数据操作**：支持String、Hash、List、Set、ZSet全部数据类型的CRUD
- ✅ **Key管理**：Key搜索、查看、删除、重命名、TTL设置
- ✅ **用户权限**：基于RBAC的用户权限控制，支持多角色多权限
- ✅ **多数据源**：支持MySQL、Oracle、人大金仓三种数据库
- ✅ **安全认证**：JWT Token认证，接口权限控制
- ✅ **Docker部署**：提供完整的Docker镜像和编排文件

### 扩展功能（待开发）
- ⏳ 实时监控和告警
- ⏳ 数据备份与恢复
- ⏳ 集群拓扑可视化
- ⏳ 慢查询分析
- ⏳ Redis命令审计

## 技术栈

### 后端技术
- **框架**：SpringBoot 2.7.18
- **安全**：Spring Security + JWT
- **ORM**：MyBatis-Plus 3.5.x
- **Redis客户端**：Lettuce + Redisson
- **数据库连接池**：Druid（支持多数据源）
- **任务调度**：Quartz
- **监控**：Micrometer + Prometheus

### 前端技术
- **框架**：Vue 3.3.x + Composition API
- **构建工具**：Vite 4.x
- **UI框架**：Element Plus 2.x
- **状态管理**：Pinia
- **路由**：Vue Router 4.x
- **HTTP客户端**：Axios
- **图表**：ECharts

## 快速开始

### 前置要求
- Docker 20.10+
- Docker Compose 1.29+

### Docker Compose部署（推荐）

1. 克隆项目
```bash
git clone <repository-url>
cd lanlan-redis-manager
```

2. 启动服务
```bash
docker-compose up -d
```

3. 访问系统
- 前端地址：http://localhost
- 后端接口：http://localhost:8080/api
- 默认账号：admin / admin123

4. 演示Redis实例
系统会自动启动一个Redis演示实例：
- 地址：localhost:6379
- 密码：demo123456

### 本地开发

#### 后端开发

1. 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+ / Oracle 11g+ / 人大金仓 V8

2. 配置数据库
```bash
# 创建数据库
CREATE DATABASE redis_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入初始化脚本
mysql -u root -p redis_manager < docker/init-db/mysql/init.sql
```

3. 修改配置
编辑 `backend/src/main/resources/application-dev.yml`，配置数据库连接信息。

4. 启动后端
```bash
cd backend
mvn spring-boot:run
```

#### 前端开发

1. 环境要求
- Node.js 18+
- npm 9+

2. 安装依赖
```bash
cd frontend
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

4. 访问前端
打开浏览器访问：http://localhost:3000

## 系统配置

### 后端配置

主要配置文件：`backend/src/main/resources/application.yml`

#### 数据库配置
```yaml
spring:
  datasource:
    druid:
      mysql:
        url: jdbc:mysql://localhost:3306/redis_manager
        username: root
        password: root
      oracle:
        url: jdbc:oracle:thin:@localhost:1521:orcl
        username: redis_manager
        password: redis_manager
      kingbase:
        url: jdbc:kingbase8://localhost:54321/redis_manager
        username: redis_manager
        password: redis_manager
```

#### JWT配置
```yaml
jwt:
  secret: your-secret-key-here
  expiration: 86400000  # 24小时
```

### 前端配置

主要配置文件：`frontend/vite.config.js`

#### API代理配置
```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 数据库支持

### MySQL
- 版本：5.7+
- 驱动：mysql-connector-java
- 初始化脚本：`docker/init-db/mysql/init.sql`

### Oracle
- 版本：11g+
- 驱动：ojdbc8
- 需手动执行初始化脚本

### 人大金仓
- 版本：V8
- 驱动：kingbase8（需手动放置到`backend/lib/`目录）
- 需手动执行初始化脚本

## Redis支持

### 单机模式（Standalone）
```json
{
  "name": "Redis单机",
  "connectionType": "standalone",
  "host": "localhost",
  "port": 6379,
  "password": "your-password",
  "database": 0
}
```

### 哨兵模式（Sentinel）
```json
{
  "name": "Redis哨兵",
  "connectionType": "sentinel",
  "host": "localhost",
  "port": 26379,
  "password": "your-password",
  "masterName": "mymaster",
  "sentinelNodes": "localhost:26380,localhost:26381"
}
```

### 集群模式（Cluster）
```json
{
  "name": "Redis集群",
  "connectionType": "cluster",
  "host": "localhost",
  "port": 7000,
  "password": "your-password",
  "clusterNodes": "localhost:7001,localhost:7002"
}
```

## API文档

### 认证接口
- POST `/api/auth/login` - 用户登录
- POST `/api/auth/logout` - 用户登出

### 实例管理
- GET `/api/redis/instance/list` - 获取实例列表
- GET `/api/redis/instance/page` - 分页查询实例
- POST `/api/redis/instance` - 创建实例
- PUT `/api/redis/instance` - 更新实例
- DELETE `/api/redis/instance/{id}` - 删除实例
- POST `/api/redis/instance/test` - 测试连接
- GET `/api/redis/instance/{id}/info` - 获取实例信息

### 数据操作
- GET `/api/redis/data/scan` - 扫描Key
- GET `/api/redis/data/key/info` - 获取Key信息
- GET `/api/redis/data/key/value` - 获取Key值
- DELETE `/api/redis/data/key` - 删除Key
- PUT `/api/redis/data/key/rename` - 重命名Key
- PUT `/api/redis/data/key/expire` - 设置TTL

## 权限说明

### 默认角色
- **超级管理员（ROLE_SUPER_ADMIN）**：拥有所有权限

### 权限列表
- `system:user:*` - 用户管理权限
- `system:role:*` - 角色管理权限
- `redis:instance:*` - 实例管理权限
- `redis:data:*` - 数据操作权限

## 常见问题

### 1. 连接Redis失败
- 检查Redis服务是否启动
- 检查防火墙和端口是否开放
- 确认密码配置正确

### 2. 数据库连接失败
- 检查数据库服务是否启动
- 确认数据库连接配置正确
- 检查数据库用户权限

### 3. 前端无法访问后端
- 检查后端服务是否启动
- 确认API代理配置正确
- 检查CORS跨域配置

### 4. Docker部署失败
- 检查Docker和Docker Compose版本
- 确认端口没有被占用
- 查看容器日志：`docker-compose logs -f`

## 项目结构

```
lanlan-redis-manager/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/lanlan/redis/
│   │   │   │   ├── common/    # 公共模块
│   │   │   │   ├── auth/      # 认证授权模块
│   │   │   │   ├── redis/     # Redis管理模块
│   │   │   │   ├── data/      # 数据操作模块
│   │   │   │   └── Application.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── mapper/
│   │   └── test/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/               # API接口
│   │   ├── components/        # 组件
│   │   ├── router/            # 路由
│   │   ├── stores/            # 状态管理
│   │   ├── utils/             # 工具函数
│   │   ├── views/             # 页面
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   ├── vite.config.js
│   ├── nginx.conf
│   └── Dockerfile
├── docker/
│   └── init-db/               # 数据库初始化脚本
│       ├── mysql/
│       ├── oracle/
│       └── kingbase/
├── docker-compose.yml
└── README.md
```

## 📚 文档

### 权限管理文档
- [完整权限清单](docs/PERMISSIONS.md) - 详细的权限说明和使用场景
- [快速参考表](docs/PERMISSIONS-QUICK-REFERENCE.md) - 权限快速查询
- [权限更新指南](docs/PERMISSIONS-UPDATE-GUIDE.md) - 如何更新和管理权限

### 部署文档
- [部署指南](DEPLOY.md) - Docker和独立部署详细说明

### 开发文档
- [项目计划](Redis云.plan.md) - 项目架构和实现计划
- [API文档](#api接口) - 见上文API接口部分

---

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

本项目采用 MIT 许可证。

## 联系方式

- 作者：lanlanxiaoxin
- 邮箱：lanlanxiaoxin@163.com
- 项目地址：https://gitee.com/lanlanxiaoxin/lanlan-redis-manager

## 致谢

感谢以下开源项目：
- Spring Boot
- Vue.js
- Element Plus
- Lettuce
- MyBatis-Plus

