# 智慧社区服务管理平台

> 基于 Spring Boot 3 + MyBatis-Plus + Redis + WebSocket 的社区服务管理系统

## 部署架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        本地开发环境                               │
│                                                                 │
│    ┌───────────────────────────────────────────────────────┐    │
│    │            Spring Boot Application                    │    │
│    │                    :8080                               │    │
│    └───────────────────────────────────────────────────────┘    │
│                              │                                  │
└──────────────────────────────┼──────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Docker 服务器 (10.107.248.40)                  │
│                                                                 │
│    ┌─────────────────┐                ┌─────────────────┐      │
│    │      MySQL       │                │      Redis       │      │
│    │      8.0         │                │    7-alpine      │      │
│    │     :3306        │                │      :6379       │      │
│    └─────────────────┘                └─────────────────┘      │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

## 环境要求

### Docker 服务器 (10.107.248.40)
- Docker 20.10+
- Docker Compose 2.0+
- 开放端口：3306 (MySQL)、6379 (Redis)

### 本地开发环境
- JDK 17+
- Maven 3.8+
- IDE (IntelliJ IDEA / Eclipse)

## 快速开始

### 1. 在 Docker 服务器上启动 MySQL 和 Redis

```bash
# 将项目文件上传到 Docker 服务器
scp -r smart-community/ user@10.107.248.40:/opt/

# 登录 Docker 服务器
ssh user@10.107.248.40

# 进入项目目录
cd /opt/smart-community

# 启动服务
./docker-start.sh start

# 或者使用 docker-compose
docker-compose up -d
```

### 2. 在本地启动应用

```bash
# 进入项目目录
cd smart-community

# 使用 Maven 启动
mvn spring-boot:run

# 或者在 IDE 中直接运行 SmartCommunityApplication.java
```

### 3. 访问应用

- 接口文档：http://localhost:8080/doc.html
- 健康检查：http://localhost:8080/actuator/health

## 测试账号

| 用户名 | 密码 | 角色 | 所属社区 |
|--------|------|------|---------|
| admin | 123456 | 社区管理员 | 阳光花园社区 |
| resident01 | 123456 | 居民 | 阳光花园社区 |
| resident02 | 123456 | 居民 | 阳光花园社区 |
| worker01 | 123456 | 物业人员 | 阳光花园社区 |
| worker02 | 123456 | 物业人员 | 阳光花园社区 |

## 核心功能

### 1. 多租户数据隔离
- 基于 MyBatis-Plus TenantLineHandler 实现行级数据隔离
- 通过 ThreadLocal + 拦截器自动注入 tenant_id
- 业务代码零侵入

### 2. 物业报修模块
- 居民提交报修 → 物业抢单 → 维修进度更新 → 验收评价
- Redis 分布式锁 + 数据库乐观锁，解决并发抢单问题
- 状态机管理工单状态流转
- WebSocket 实时推送维修进度

### 3. 缴费管理
- 物业费、水费、电费等账单管理
- 模拟在线缴费
- 缴费统计

### 4. 公告推送
- 管理员发布通知、活动、紧急公告
- 已读/未读状态管理
- WebSocket 实时推送

## API 接口

### 认证接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |

### 报修接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/repair/submit | 提交报修 |
| GET | /api/repair/my-list | 我的报修 |
| GET | /api/repair/{id} | 工单详情 |
| POST | /api/repair/{id}/evaluate | 验收评价 |
| GET | /api/repair/pending | 待接单列表 |
| POST | /api/repair/{id}/accept | 接单 |
| PUT | /api/repair/{id}/status | 更新状态 |
| GET | /api/repair/worker-list | 物业工单 |

### 缴费接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/bill/list | 账单列表 |
| GET | /api/bill/{id} | 账单详情 |
| POST | /api/bill/{id}/pay | 缴费 |
| GET | /api/bill/statistics | 缴费统计 |

### 公告接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/announcement/list | 公告列表 |
| GET | /api/announcement/{id} | 公告详情 |
| POST | /api/announcement/{id}/read | 标记已读 |
| GET | /api/announcement/unread | 未读数量 |
| POST | /api/admin/announcement/publish | 发布公告 |
| PUT | /api/admin/announcement/{id} | 编辑公告 |
| DELETE | /api/admin/announcement/{id} | 删除公告 |

## 配置说明

### 数据库配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://10.107.248.40:3306/smart_community?...
    username: community
    password: community123456
```

### Redis 配置

```yaml
spring:
  data:
    redis:
      host: 10.107.248.40
      port: 6379
```

## Docker 管理命令

```bash
# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f mysql
docker-compose logs -f redis

# 停止服务
docker-compose down

# 停止并删除数据
docker-compose down -v

# 重启服务
docker-compose restart
```

## 常见问题

### 1. 无法连接到 MySQL

检查：
- Docker 服务器防火墙是否开放 3306 端口
- MySQL 容器是否正常运行：`docker-compose ps`
- 网络是否通畅：`ping 10.107.248.40`

### 2. 无法连接到 Redis

检查：
- Docker 服务器防火墙是否开放 6379 端口
- Redis 容器是否正常运行：`docker-compose ps`

### 3. 数据库初始化失败

手动执行初始化脚本：
```bash
# 进入 MySQL 容器
docker exec -it community-mysql bash

# 登录 MySQL
mysql -u root -proot123456

# 执行初始化脚本
source /docker-entrypoint-initdb.d/init-schema.sql
source /docker-entrypoint-initdb.d/init-data.sql
```

## 许可证

MIT License
