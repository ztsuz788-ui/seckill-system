# ⚡ Seckill System - 高并发秒杀系统

基于 Spring Boot、MySQL、Redis、Lua、RabbitMQ 和 Vue 3 构建的前后端分离秒杀系统。

项目围绕秒杀业务中的库存超卖、重复下单、并发请求、异步订单处理、消息重复消费和库存一致性等问题展开，逐步实现从基础业务开发到 Redis 缓存优化、消息队列异步处理、前端管理系统、并发测试及云服务器部署的完整业务链路。

**项目重点：Redis + Lua 库存原子扣减、RabbitMQ 异步下单、MySQL 事务、消息消费幂等及 Docker 容器化部署。**

---

## 1. 项目介绍

本项目模拟电商平台限时抢购场景，采用前后端分离架构。

系统主要解决以下问题：

- 高并发请求对数据库造成的压力。
- 多个用户同时购买导致的库存超卖。
- 同一用户重复购买。
- 同步下单造成请求线程等待时间过长。
- RabbitMQ 消息重复消费。
- Redis 库存与 MySQL 数据之间的一致性问题。

核心实现：

- 使用 Redis 缓存活动商品库存，减少数据库直接访问。
- 使用 Lua 脚本实现库存检查与扣减的原子操作。
- 使用 RabbitMQ 实现秒杀订单异步处理。
- 使用 Publisher Confirm 和 Publisher Return 检查消息发送与路由情况。
- 使用 MySQL 事务保证数据库库存扣减和订单创建的一致性。
- 使用消息记录表和数据库唯一索引实现消费幂等。
- 使用 Redis 库存补偿机制处理部分业务失败场景。
- 使用 Vue 3 和 Element Plus 实现用户端和管理端页面。
- 使用 Docker Compose 部署前端、后端及相关中间件。

## 2. 技术栈

| 技术 | 使用版本 / 说明 | 主要用途 |
|---|---|---|
| Java | Java 25 | 核心开发语言 |
| Spring Boot | 3.5.16 | 后端应用框架 |
| Maven | 3.9.12 | 项目依赖管理 |
| MySQL | 本地开发 9.x；云端部署 8.4 | 业务数据持久化 |
| MyBatis | 3.0.5 | 数据库访问 |
| Redis | 7.x | 活动库存缓存 |
| Lua | Redis Lua Script | 库存原子扣减 |
| RabbitMQ | 4.x | 异步消息处理 |
| Spring AMQP | Spring Boot Starter | RabbitMQ 集成 |
| Jackson | Spring Boot 集成 | 消息 JSON 序列化 |
| Vue 3 | Vue 3 | 前端框架 |
| Element Plus | Element Plus | 前端组件库 |
| Axios | Axios | HTTP 请求 |
| Vue Router | Vue Router | 前端路由 |
| Nginx | Nginx | 静态资源服务及反向代理 |
| Docker | Docker Engine | 容器化 |
| Docker Compose | Compose | 多容器编排 |
| JMeter / Apifox | 测试工具 | 接口及并发测试 |
| Git / GitHub | - | 版本管理 |

## 3. 系统架构

### 3.1 整体架构

```text
                    Client
                       |
                       |
                 Nginx :80
                       |
              +--------+--------+
              |                 |
           Vue 3             REST API
                                 |
                           Spring Boot
                                 |
                         Seckill Controller
                                 |
                          Seckill Service
                                 |
                           Redis + Lua
                                 |
                       Atomic Stock Deduction
                                 |
                         RabbitMQ Producer
                                 |
                        Publisher Confirm
                                 |
                          RabbitMQ Broker
                                 |
                         Seckill Consumer
                                 |
                          Idempotency Check
                                 |
                          MySQL Transaction
                                 |
                   +-------------+-------------+
                   |             |             |
               Deduct Stock  Create Order  Message Log
                   |             |             |
                   +-------------+-------------+
                                 |
                            Consumer ACK
```

### 3.2 核心组件职责

| 组件 | 职责 |
|---|---|
| Vue 3 | 用户端和管理端页面 |
| Nginx | 前端静态资源服务、API 反向代理 |
| Controller | 接收 HTTP 请求，返回统一响应 |
| Service | 处理秒杀业务逻辑 |
| Redis | 缓存活动商品库存 |
| Lua | 保证 Redis 库存检查与扣减的原子性 |
| RabbitMQ Producer | 发送秒杀订单消息 |
| RabbitMQ Broker | 接收、路由和存储消息 |
| RabbitMQ Consumer | 消费消息并处理订单 |
| MySQL | 保存订单、商品、活动及消息处理记录 |
| Message Log | 记录消息消费状态，实现消费幂等 |

## 4. 前端功能

项目使用 Vue 3 + Element Plus 实现前端页面。

### 4.1 用户端

| 页面 | 路由 | 功能 |
|---|---|---|
| 登录页面 | `/login` | 用户登录 |
| 商品列表 | `/products` | 浏览商品 |
| 商品详情 | `/products/:id` | 查看商品详情和秒杀活动 |
| 订单列表 | `/orders` | 查看当前用户订单 |
| 订单详情 | `/orders/:id` | 查看订单详情 |

### 4.2 管理端

| 页面 | 路由 | 功能 |
|---|---|---|
| 管理端入口 | `/admin` | 管理端首页 |
| 商品管理 | `/admin/products` | 商品新增、编辑、上下架及图片上传 |
| 活动管理 | `/admin/activities` | 秒杀活动创建和管理 |
| 活动商品管理 | `/admin/activity-products` | 关联活动与商品 |

### 4.3 主要业务操作

**商品管理**

- 商品新增、编辑。
- 商品图片上传。
- 商品上下架。
- 商品库存管理。

**秒杀活动管理**

- 创建秒杀活动。
- 设置活动开始时间和结束时间。
- 管理活动状态。

**活动商品管理**

- 选择活动和商品。
- 设置秒杀价格。
- 设置活动库存。
- 建立活动与商品之间的关联关系。

**用户秒杀**

- 浏览商品。
- 查看商品关联活动。
- 提交秒杀请求。
- 查询异步下单处理结果。
- 查看订单信息。

## 5. 核心业务流程

### 5.1 同步秒杀流程

```http
POST /api/orders/seckill?userId=1&activityProductId=2
```

业务流程：

1. 校验用户 ID 和活动商品 ID。
2. 查询活动商品及对应活动。
3. 检查活动状态和有效时间。
4. 使用 Redis Lua 脚本原子扣减库存。
5. Redis 扣减成功后进入 MySQL 事务。
6. 扣减 MySQL 活动商品库存。
7. 创建秒杀订单。
8. 数据库操作失败时尝试恢复 Redis 库存。
9. 返回订单信息。

### 5.2 异步秒杀流程

```http
POST /api/orders/seckill/async?userId=1&activityProductId=2
```

**第一阶段：请求接收与库存预扣减**

1. Controller 接收秒杀请求。
2. 校验活动商品和活动状态。
3. 检查活动有效时间。
4. 调用 Redis Lua 脚本扣减库存。
5. 库存不足时直接拒绝请求。
6. 库存扣减成功后生成唯一 messageId。

**第二阶段：消息发送**

1. 创建秒杀消息对象。
2. 将消息序列化为 JSON。
3. 发送消息到 RabbitMQ。
4. 使用 Publisher Confirm 确认消息是否被 Broker 接收。
5. 通过 Publisher Return 检查消息是否成功路由到队列。

**第三阶段：消息消费与订单创建**

1. Consumer 接收秒杀消息。
2. 检查 messageId 是否已经处理成功。
3. 如果已经处理，则直接 ACK。
4. 如果尚未处理，则进入数据库事务。
5. 创建消息处理记录。
6. 校验活动和活动商品。
7. 扣减 MySQL 活动库存。
8. 创建秒杀订单。
9. 将消息处理状态更新为成功。
10. 数据库事务提交后执行 ACK。

**第四阶段：失败处理**

- 业务拒绝：尝试恢复 Redis 库存。
- 系统异常：当前实现使用 NACK 且不重新入队，将消息交给死信交换机。
- 同一 messageId 重复消费：已经成功处理的消息直接 ACK。

## 6. 核心技术实现

### 6.1 Redis + Lua 原子扣减库存

Redis Key：

```text
seckill:stock:{activityProductId}
```

例如：

```text
seckill:stock:2
```

Lua 脚本：

```lua
local stock = tonumber(redis.call('GET', KEYS[1]))

if stock == nil or stock <= 0 then
    return 0
end

redis.call('DECR', KEYS[1])

return 1
```

实现思路：

1. 获取 Redis 中的库存。
2. 判断库存是否存在且大于 0。
3. 库存不足返回 0。
4. 库存充足则执行 DECR。
5. 返回 1 表示扣减成功。

**技术价值：**

Lua 脚本在 Redis 中执行期间不会与其他客户端命令交错执行，因此库存检查和扣减可以作为一个原子操作完成。

### 6.2 RabbitMQ 异步处理

主要组件：

- Direct Exchange
- Queue
- Routing Key
- Producer
- Consumer
- Publisher Confirm
- Publisher Return
- Manual ACK
- Dead Letter Exchange
- Dead Letter Queue

配置：

```yaml
spring:
  rabbitmq:
    publisher-confirm-type: correlated
    publisher-returns: true

    template:
      mandatory: true

    listener:
      simple:
        acknowledge-mode: manual
```

其中：

- Publisher Confirm ACK：表示 Broker 已确认接收消息。
- Publisher Return：用于检测消息无法路由到队列的情况。
- Consumer ACK：表示消费者已经完成消息处理。

三者的作用不同，不能混为一谈。

### 6.3 MySQL 事务

订单创建过程中，以下操作放在同一个 MySQL 事务中：

```text
创建消息处理记录
       |
校验活动商品
       |
扣减活动库存
       |
创建秒杀订单
       |
更新消息处理状态
       |
事务提交
```

使用：

```java
@Transactional(rollbackFor = Exception.class)
```

保证数据库操作失败时，事务中的数据库变更能够回滚。

### 6.4 消息消费幂等

创建消息记录表：

```text
mq_message_log
```

通过唯一索引限制同一消息 ID 重复插入：

```sql
UNIQUE KEY uk_message_id (message_id)
```

订单表设置唯一约束：

```sql
UNIQUE KEY uk_user_activity_product
(user_id, activity_product_id)
```

限制同一个用户对同一个活动商品重复下单。

### 6.5 Redis 库存补偿

异步秒杀中，Redis 库存扣减和 MySQL 事务不属于同一个事务。

因此，当消息消费出现业务拒绝时，需要恢复 Redis 库存。

项目通过 Lua 脚本实现带消息 ID 的补偿，使用：

```text
seckill:compensated:{messageId}
```

记录补偿状态，并设置 7 天过期时间。

注意：该实现属于教学项目中的补偿方案，Redis 补偿记录过期后仍存在重复补偿风险，生产环境需要持久化补偿记录及对账机制。

## 7. 数据库设计

项目目前包含六张主要业务及消息记录表。

| 表名 | 说明 |
|---|---|
| seckill_user | 用户表 |
| product | 商品表 |
| seckill_activity | 秒杀活动表 |
| seckill_activity_product | 活动商品关联表 |
| seckill_order | 秒杀订单表 |
| mq_message_log | MQ 消息处理记录表 |

### 7.1 库存设计

| 字段 | 含义 |
|---|---|
| product.total_stock | 商品当前实际剩余总库存 |
| product.available_stock | 尚未分配给活动的库存 |
| seckill_activity_product.total_stock | 活动初始分配库存 |
| seckill_activity_product.available_stock | 活动当前剩余库存 |

例如：

商品初始库存为 1000，活动分配 100 件。

活动开始前：

```text
商品总库存：1000
商品可分配库存：900

活动总库存：100
活动剩余库存：100
```

成功销售 50 件后：

```text
商品总库存：950
商品可分配库存：900

活动总库存：100
活动剩余库存：50
```

## 8. 项目主要接口

### 8.1 商品接口

```http
GET    /api/products
GET    /api/products/{id}
POST   /api/products
PUT    /api/products/{id}
DELETE /api/products/{id}
```

### 8.2 秒杀活动接口

```http
GET    /api/activities
GET    /api/activities/{id}
POST   /api/activities
PUT    /api/activities/{id}
DELETE /api/activities/{id}
```

### 8.3 订单接口

同步秒杀：

```http
POST /api/orders/seckill?userId=1&activityProductId=2
```

异步秒杀：

```http
POST /api/orders/seckill/async?userId=1&activityProductId=2
```

根据订单 ID 查询：

```http
GET /api/orders/{id}
```

根据订单编号查询：

```http
GET /api/orders/no/{orderNo}
```

说明：接口参数、权限要求和响应结构以当前 Controller 实现为准。

## 9. 项目部署

### 9.1 部署环境

项目已部署到阿里云 ECS：

- 操作系统：Ubuntu 22.04
- CPU：2 核
- 内存：8GB
- Docker Engine
- Docker Compose

部署目录：

```text
/opt/seckill
```

公网访问地址：

```text
http://<ECS公网IP>
```

### 9.2 Docker 容器架构

使用 Docker Compose 管理五个容器：

| 容器 | 作用 |
|---|---|
| seckill-frontend | Vue 前端及 Nginx |
| seckill-backend | Spring Boot 后端 |
| seckill-mysql | MySQL 8.4 |
| seckill-redis | Redis 7 |
| seckill-rabbitmq | RabbitMQ 4 |

### 9.3 构建镜像

```bash
docker compose build
```

### 9.4 启动服务

```bash
docker compose up -d
```

### 9.5 查看容器状态

```bash
docker compose ps
```

### 9.6 查看后端日志

```bash
docker compose logs --tail=100 backend
```

### 9.7 数据迁移

通过 mysqldump 导出本地数据库：

```bash
mysqldump -u root -p \
  --single-transaction \
  --routines \
  --triggers \
  --set-gtid-purged=OFF \
  seckill > seckill_backup.sql
```

使用 SCP 上传 SQL 文件：

```bash
scp seckill_backup.sql root@<ECS公网IP>:/opt/seckill/
```

在 ECS 上导入：

```bash
docker compose exec -T mysql sh -c \
  'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot seckill' \
  < seckill_backup.sql
```

迁移后核对数据库记录：

| 数据表 | 记录数 |
|---|---:|
| seckill_user | 25 |
| product | 7 |
| seckill_activity | 7 |
| seckill_order | 42 |
| mq_message_log | 43 |

### 9.8 Nginx 反向代理

项目使用 Nginx 作为统一入口：

- `/`：返回 Vue 前端页面。
- `/api/`：转发至 Spring Boot 后端。
- `/uploads/`：访问后端上传资源。

MySQL、Redis、RabbitMQ 和 Spring Boot 不直接向公网开放业务端口。

### 9.9 数据持久化

Docker Compose 为 MySQL、Redis 和 RabbitMQ 配置持久化 Volume。

容器重新创建时，数据不会因为普通的容器重建而自动丢失。

后端上传文件通过目录挂载保存到服务器文件系统。

### 9.10 部署验收结果

| 验收项目 | 状态 |
|---|---|
| ECS 服务器创建 | 已完成 |
| Ubuntu 环境准备 | 已完成 |
| Docker 安装与配置 | 已完成 |
| 前端镜像构建 | 已完成 |
| 后端镜像构建 | 已完成 |
| MySQL 部署 | 已完成 |
| Redis 部署 | 已完成 |
| RabbitMQ 部署 | 已完成 |
| Nginx 反向代理 | 已完成 |
| 数据库迁移 | 已完成 |
| Spring Boot 启动 | 已完成 |
| RabbitMQ 连接验证 | 已完成 |
| 公网页面访问 | 已完成 |
| 用户登录验证 | 已完成 |
| 商品和管理页面验证 | 已完成 |

**当前部署版本已完成公网访问及核心管理页面验证。**

## 10. 并发测试与验证

项目使用 Apifox 和 JMeter 对 Redis 库存扣减及异步秒杀业务进行测试。

不同测试批次的请求量、并发模型和指标不能直接合并比较。

### 10.1 Redis Lua 库存扣减测试

测试场景：

- 初始库存：10
- 虚拟用户数：100
- 测试时长：1 分钟

测试结果：

| 指标 | 结果 |
|---|---:|
| 总请求次数 | 5117 |
| 平均 RPS | 77.98 |
| 平均响应时间 | 5ms |
| HTTP 失败率 | 0% |
| Redis 成功次数 | 10 |
| Redis 失败次数 | 5107 |
| 最终库存 | 0 |

验证结果：

- 仅有 10 次库存扣减成功。
- 5107 次业务请求未能获得库存。
- 最终库存为 0。
- 本轮测试未观察到超卖。

### 10.2 Apifox 异步秒杀测试

测试场景：

- 活动商品初始剩余库存：17
- 测试用户：20 个
- 并发虚拟用户数：20
- 测试时长：1 分钟

测试结果：

| 指标 | 结果 |
|---|---:|
| 总请求数 | 1124 |
| 平均 RPS | 17.2 |
| 平均响应时间 | 6ms |
| P90 | 8ms |
| P95 | 10ms |
| P99 | 36ms |
| HTTP 失败率 | 74.38% |

业务验证结果：

| 验证项 | 结果 |
|---|---:|
| 初始活动库存 | 17 |
| 新增成功订单 | 17 |
| 最终 MySQL 活动库存 | 0 |
| 最终 Redis 库存 | 0 |
| 活动商品总订单数 | 20 |
| 不重复用户数 | 20 |
| 重复用户订单 | 0 |

说明：

- 原有订单 3 笔。
- 本次压力测试新增成功订单 17 笔。
- 总订单数为 20。
- 消息记录表中有 18 条成功的秒杀消息记录，其中包含此前已经完成的 1 条异步订单消息。

HTTP 失败率包含业务拒绝等情况，不能直接等同于系统故障率。

### 10.3 JMeter 异步秒杀测试

另一次 JMeter 测试结果：

| 指标 | 结果 |
|---|---:|
| 总请求数 | 983 |
| 吞吐量 | 15.08 req/s |
| 平均响应时间 | 4ms |
| P90 | 5ms |
| P95 | 8ms |
| P99 | 26ms |
| 最大响应时间 | 102ms |
| HTTP 失败率 | 0% |

本轮测试使用活动商品库存 2，最终创建 2 笔订单，Redis 和 MySQL 库存均为 0。

**本轮测试未观察到超卖。**

注意：HTTP 错误率为 0% 不代表业务成功率为 100%，库存不足、重复购买等业务拒绝也可能返回正常 HTTP 响应。

以上测试结果仅代表对应测试环境和测试场景，不能直接推断系统最大承载能力。

## 11. 已知问题与后续优化

当前项目已经实现主要业务链路，但距离生产级系统仍有一定差距。

### 11.1 消息可靠性

- 引入 Outbox 本地消息表。
- 完善 Publisher Confirm 超时处理。
- 增加消息发送状态管理。
- 增加消息重试和失败告警。
- 完善消息状态对账机制。

### 11.2 库存一致性

- 将 Redis 补偿记录持久化。
- 完善补偿失败后的重试机制。
- 增加 Redis 与 MySQL 库存对账。
- 完善活动结束后的剩余库存释放流程。

### 11.3 消费幂等

- 使用数据库原子占位优化消息消费幂等。
- 完善并发重复消息处理。
- 区分业务拒绝和系统异常。
- 完善死信消息处理流程。

### 11.4 系统功能与安全

- 从认证主体获取用户身份，避免客户端任意指定 userId。
- 完善订单状态流转。
- 增加支付和订单超时处理。
- 完善 JWT 与 Spring Security 生产环境配置。
- 配置 HTTPS。
- 增加日志、监控和异常告警。

### 11.5 部署与性能优化

- 完善 Docker 镜像构建和发布流程。
- 使用 JMeter 进行更系统的压力测试。
- 分析线程池、数据库连接池和 MQ 消费者配置。
- 增加自动化部署流程。

## 12. 本地环境搭建

### 12.1 环境要求

- JDK 25
- Maven 3.9+
- MySQL
- Redis
- RabbitMQ
- Node.js
- npm

### 12.2 克隆项目

```bash
git clone https://github.com/ztsuz788-ui/seckill-system.git

cd seckill-system
```

### 12.3 初始化 MySQL

创建数据库：

```sql
CREATE DATABASE seckill
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

执行项目中的：

```text
sql/init.sql
```

注意：初始化脚本用于空数据库初始化，不要直接对已有业务数据的数据库重复执行。

### 12.4 配置环境变量

项目配置文件使用环境变量：

```yaml
spring:
  datasource:
    username: root
    password: ${DB_PASSWORD}
```

启动前配置：

```bash
export DB_PASSWORD='你的MySQL密码'
```

不要将真实数据库密码、JWT 密钥或 RabbitMQ 密码提交到 GitHub。

### 12.5 启动 Redis

macOS 可以使用 Homebrew：

```bash
brew install redis

brew services start redis
```

检查 Redis：

```bash
redis-cli PING
```

正常情况下返回：

```text
PONG
```

### 12.6 启动 RabbitMQ

```bash
brew install rabbitmq

brew services start rabbitmq
```

启用管理插件：

```bash
rabbitmq-plugins enable rabbitmq_management
```

管理页面：

```text
http://localhost:15672
```

根据本地 RabbitMQ 实际配置使用对应账号和密码。

### 12.7 启动 Spring Boot

在 IDEA 中打开项目，等待 Maven 依赖加载完成。

配置数据库等必要环境变量，启动 Spring Boot 主程序。

### 12.8 启动前端

进入前端目录：

```bash
cd frontend
```

安装依赖：

```bash
npm ci
```

启动开发服务器：

```bash
npm run dev
```

前端地址以 Vite 启动终端显示为准。

## 13. 项目状态

| 模块 | 状态 |
|---|---|
| 商品 CRUD | 已完成 |
| 秒杀活动 CRUD | 已完成 |
| 活动商品管理 | 已完成 |
| 用户登录 | 已完成 |
| 用户端页面 | 已完成 |
| 管理端页面 | 已完成 |
| 基础订单业务 | 已完成 |
| Redis 库存缓存 | 已完成 |
| Lua 原子扣减 | 已完成 |
| RabbitMQ 消息发送 | 已完成 |
| RabbitMQ 消息消费 | 已完成 |
| Publisher Confirm / Return | 已完成 |
| Consumer Manual ACK | 已完成 |
| 消息消费幂等 | 已完成基础实现 |
| Redis 库存补偿 | 已完成基础实现 |
| 并发秒杀测试 | 已完成 |
| Docker 容器化部署 | 已完成 |
| 阿里云 ECS 部署 | 已完成 |
| Nginx 反向代理 | 已完成 |
| 公网访问验证 | 已完成 |
| HTTPS | 待完善 |
| 生产级监控与告警 | 待完善 |
| 消息可靠性增强 | 后续优化 |
| 库存对账机制 | 后续优化 |

---

**Author:** zuhao zhang

**Project:** Seckill System

**Backend:** Java / Spring Boot / MySQL / Redis / RabbitMQ

**Frontend:** Vue 3 / Element Plus / Axios

**Deployment:** Docker / Docker Compose / Nginx / Alibaba Cloud ECS