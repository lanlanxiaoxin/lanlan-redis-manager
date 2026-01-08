# Redis云管理平台部署文档

## 部署方式选择

### 1. Docker Compose部署（推荐）
适用于快速部署和测试环境。

### 2. 独立部署
适用于生产环境，可以更灵活地配置各个组件。

### 3. Kubernetes部署
适用于大规模生产环境（暂未提供K8s配置文件）。

## Docker Compose部署

### 环境要求
- 操作系统：Linux / macOS / Windows
- Docker：20.10+
- Docker Compose：1.29+
- 内存：至少4GB
- 硬盘：至少10GB

### 部署步骤

#### 1. 下载项目
```bash
git clone <repository-url>
cd lanlan-redis-manager
```

#### 2. 配置环境变量（可选）
编辑 `docker-compose.yml`，根据需要修改以下配置：
- MySQL密码
- JWT密钥
- 端口映射

#### 3. 构建并启动
```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f
```

#### 4. 验证部署
```bash
# 检查容器状态
docker-compose ps

# 所有容器应该处于Up状态
```

#### 5. 访问系统
- 前端：http://your-server-ip
- 后端：http://your-server-ip:8080/api
- 默认账号：admin / admin123

#### 6. 停止服务
```bash
docker-compose down
```

#### 7. 数据持久化
Docker Compose配置已经包含了MySQL数据持久化。数据将保存在Docker Volume中。

查看数据卷：
```bash
docker volume ls | grep redis-manager
```

## 独立部署

### 后端部署

#### 1. 环境准备
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+ / Oracle 11g+ / 人大金仓 V8

#### 2. 配置数据库

##### MySQL
```sql
CREATE DATABASE redis_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

导入初始化脚本：
```bash
mysql -u root -p redis_manager < docker/init-db/mysql/init.sql
```

##### Oracle
```sql
CREATE USER redis_manager IDENTIFIED BY redis_manager;
GRANT CONNECT, RESOURCE TO redis_manager;
```

手动执行SQL脚本（需要转换MySQL语法）。

##### 人大金仓
```sql
CREATE USER redis_manager WITH PASSWORD 'redis_manager';
CREATE DATABASE redis_manager OWNER redis_manager;
```

手动执行SQL脚本（需要转换MySQL语法）。

#### 3. 修改配置
编辑 `backend/src/main/resources/application-prod.yml`：

```yaml
spring:
  datasource:
    druid:
      mysql:
        url: jdbc:mysql://your-mysql-host:3306/redis_manager
        username: your-username
        password: your-password

jwt:
  secret: your-production-secret-key
```

#### 4. 编译打包
```bash
cd backend
mvn clean package -DskipTests
```

#### 5. 启动服务
```bash
java -jar target/redis-manager-1.0.0.jar --spring.profiles.active=prod
```

或者使用nohup后台运行：
```bash
nohup java -jar redis-manager-1.0.0.jar --spring.profiles.active=prod > app.log 2>&1 &
```

#### 6. 配置系统服务（可选）

创建systemd服务文件 `/etc/systemd/system/redis-manager.service`：
```ini
[Unit]
Description=Redis Manager Backend
After=network.target

[Service]
Type=simple
User=redis-manager
WorkingDirectory=/opt/redis-manager
ExecStart=/usr/bin/java -jar /opt/redis-manager/redis-manager-1.0.0.jar --spring.profiles.active=prod
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

启动服务：
```bash
systemctl daemon-reload
systemctl start redis-manager
systemctl enable redis-manager
```

### 前端部署

#### 1. 环境准备
- Node.js 18+
- nginx

#### 2. 修改API地址
编辑 `frontend/.env.production`：
```
VITE_API_BASE_URL=http://your-backend-host:8080
```

#### 3. 编译构建
```bash
cd frontend
npm install
npm run build
```

#### 4. 部署到nginx

将 `dist` 目录内容复制到nginx网站目录：
```bash
cp -r dist/* /usr/share/nginx/html/
```

配置nginx (`/etc/nginx/conf.d/redis-manager.conf`)：
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    root /usr/share/nginx/html;
    index index.html;
    
    # 前端路由
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    # API代理
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

重启nginx：
```bash
nginx -t
nginx -s reload
```

## 生产环境建议

### 安全配置

#### 1. 修改默认密码
首次登录后立即修改admin密码。

#### 2. 配置HTTPS
使用Let's Encrypt获取SSL证书：
```bash
certbot --nginx -d your-domain.com
```

#### 3. 配置防火墙
```bash
# 只允许必要的端口
ufw allow 80/tcp
ufw allow 443/tcp
ufw enable
```

#### 4. 修改JWT密钥
在生产环境中使用强密钥：
```yaml
jwt:
  secret: "your-very-strong-secret-key-at-least-256-bits"
```

### 性能优化

#### 1. JVM参数调优
```bash
java -Xms2g -Xmx4g -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -jar redis-manager-1.0.0.jar
```

#### 2. 数据库连接池
```yaml
spring:
  datasource:
    druid:
      initial-size: 10
      min-idle: 10
      max-active: 50
```

#### 3. Redis连接池
根据实际情况调整Lettuce连接池配置。

### 监控与日志

#### 1. 应用日志
配置日志输出到文件：
```yaml
logging:
  file:
    path: /var/log/redis-manager
    name: ${logging.file.path}/application.log
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30
```

#### 2. Prometheus监控
访问：http://your-host:8080/actuator/prometheus

可以集成Grafana进行可视化监控。

### 备份策略

#### 1. 数据库备份
```bash
# 每天凌晨2点备份
0 2 * * * mysqldump -u root -p redis_manager > /backup/redis_manager_$(date +\%Y\%m\%d).sql
```

#### 2. 配置备份
定期备份application.yml等配置文件。

## 故障排查

### 常见问题

#### 1. 后端启动失败
- 检查JDK版本
- 检查数据库连接配置
- 查看application.log日志

#### 2. 前端访问404
- 检查nginx配置
- 确认前端文件已正确部署
- 查看nginx错误日志

#### 3. 无法连接Redis
- 检查Redis实例是否可达
- 确认防火墙规则
- 验证密码配置

#### 4. JWT Token失效
- 检查服务器时间是否正确
- 确认JWT密钥配置一致
- 清除浏览器缓存后重新登录

### 日志位置
- 后端日志：`/var/log/redis-manager/application.log`
- nginx日志：`/var/log/nginx/error.log`
- Docker日志：`docker-compose logs -f`

## 升级指南

### Docker Compose升级
```bash
# 拉取新版本代码
git pull

# 重新构建并启动
docker-compose down
docker-compose build
docker-compose up -d
```

### 独立部署升级
1. 备份数据库
2. 停止服务
3. 替换jar包
4. 执行数据库迁移脚本（如有）
5. 启动服务
6. 验证功能

## 联系支持

如遇到部署问题，请提交Issue或联系技术支持。

