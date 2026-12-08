# ⚡ Seckill System - 高并发秒杀系统

基于 Spring Boot、MySQL、Redis、Lua 和 RabbitMQ 构建的高并发秒杀系统。

项目围绕秒杀业务中的库存超卖、重复下单、并发请求、异步订单处理、消息重复消费和库存一致性等问题展开，逐步实现从基础业务开发到 Redis 缓存优化、消息队列异步处理及并发测试的完整后端业务链路。

## 1. 项目介绍

本项目是一个前后端分离的秒杀系统后端项目，主要模拟电商平台限时抢购场景。

在传统同步秒杀模式下，大量用户同时请求秒杀接口，可能造成数据库压力过大、库存超卖和重复下单等问题。

本项目采用 Redis + Lua + RabbitMQ 的方案优化秒杀流程：

- 使用 Redis 缓存活动商品库存，减少数据库直接访问。
- 使用 Lua 脚本实现库存检查与扣减的原子操作。
- 使用 RabbitMQ 实现秒杀订单异步处理，降低请求线程等待时间。
- 使用 MySQL 事务保证数据库库存扣减和订单创建的一致性。
- 使用消息记录表和数据库唯一索引实现消费幂等。
- 使用 Redis 库存补偿机制处理部分业务失败场景。

**项目当前重点：实现并验证秒杀核心后端业务链路。**

## 2. 技术栈

| 技术 | 使用版本 / 说明 | 主要用途 |
|---|---|---|
| Java | Java 25 | 核心开发语言 |
| Spring Boot | 3.5.16 | 后端应用框架 |
| Maven | 3.9.12 | 项目依赖管理 |
| MySQL | 9.6.0 | 业务数据持久化 |
| MyBatis | 3.0.5 | 数据库访问 |
| Redis | 本地服务 | 活动库存缓存 |
| Lua | Redis Lua Script | 库存原子扣减 |
| RabbitMQ | 本地服务 | 异步消息处理 |
| Spring AMQP | Spring Boot Starter | RabbitMQ 集成 |
| Jackson | Spring Boot 集成 | 消息 JSON 序列化 |
| Git / GitHub | - | 版本管理 |

## 3. 系统架构

### 3.1 整体架构

```text
                    Client
                       |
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
          +------------+------------+
          |            |            |
      Deduct Stock  Create Order  Message Log
          |            |            |
          +------------+------------+
                       |
                  Consumer ACK
```

### 3.2 核心组件职责

| 组件 | 职责 |
|---|---|
| Controller | 接收 HTTP 请求，返回统一响应 |
| Service | 处理秒杀业务逻辑 |
| Redis | 缓存活动商品库存 |
| Lua | 保证 Redis 库存检查与扣减的原子性 |
| RabbitMQ Producer | 发送秒杀订单消息 |
| RabbitMQ Broker | 接收、路由和存储消息 |
| RabbitMQ Consumer | 消费消息并处理订单 |
| MySQL | 保存订单、商品、活动及消息处理记录 |
| Message Log | 记录消息消费状态，实现消费幂等 |

## 4. 核心业务流程

### 4.1 同步秒杀流程

同步秒杀接口：

```http
POST /api/orders/seckill?userId=1&activityProductId=2
```

业务流程：

1. 校验用户 ID 和活动商品 ID。
2. 查询活动商品及对应活动。
3. 检查活动是否启用，以及当前时间是否在活动有效期内。
4. 使用 Redis Lua 脚本原子扣减库存。
5. Redis 扣减成功后，进入 MySQL 事务。
6. 扣减 MySQL 活动商品库存。
7. 创建秒杀订单。
8. 如果数据库操作失败，尝试恢复 Redis 库存。
9. 返回订单信息。

### 4.2 异步秒杀流程

异步秒杀接口：

```http
POST /api/orders/seckill/async?userId=1&activityProductId=2
```

业务流程：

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
3. 如果已经处理，则直接 ACK，避免重复执行。
4. 如果尚未处理，则进入数据库事务。
5. 创建消息处理记录。
6. 校验活动和活动商品。
7. 扣减 MySQL 活动库存。
8. 创建秒杀订单。
9. 将消息处理状态更新为成功。
10. 数据库事务提交后，Consumer 执行 ACK。

**第四阶段：失败处理**

- 业务拒绝：尝试恢复 Redis 库存，补偿成功后 ACK。
- 系统异常：当前实现使用 NACK 且不重新入队，将消息交给死信交换机。
- 同一 messageId 重复消费：已经成功处理的消息直接 ACK。

## 5. 核心技术实现

### 5.1 Redis + Lua 原子扣减库存

使用 Redis 缓存活动商品库存：

```text
seckill:stock:{activityProductId}
```

例如：

```text
seckill:stock:2
```

库存扣减使用 Lua 脚本：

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

避免多个请求同时读取相同库存并重复扣减的问题。

### 5.2 RabbitMQ 异步处理

使用 RabbitMQ 将秒杀请求与订单创建解耦。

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

消息发送时使用唯一 messageId 关联消息确认。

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

这三者的作用不同，不能混为一谈。

### 5.3 MySQL 事务保证数据库一致性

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

### 5.4 消息消费幂等

创建消息记录表：

```text
mq_message_log
```

通过唯一索引限制同一消息 ID 重复插入：

```sql
UNIQUE KEY uk_message_id (message_id)
```

消费流程：

1. 根据 messageId 查询消息记录。
2. 如果消息状态为成功，则直接 ACK。
3. 如果没有成功记录，则尝试执行业务事务。
4. 订单创建成功后，将消息状态更新为 1。
5. 数据库唯一索引作为重复消息的最后一道防线。

此外，订单表设置唯一约束：

```sql
UNIQUE KEY uk_user_activity_product
(user_id, activity_product_id)
```

限制同一个用户对同一个活动商品重复下单。

### 5.5 Redis 库存补偿

在异步秒杀中，Redis 库存扣减和 MySQL 事务并不属于同一个事务。

因此，当消息消费出现业务拒绝时，需要恢复 Redis 库存。

项目通过 Lua 脚本实现带消息 ID 的补偿：

```text
检查补偿记录是否存在
        |
        +---- 已存在：不再补偿
        |
        +---- 不存在：恢复库存
                       |
                 写入补偿记录
                       |
                    返回成功
```

使用：

```text
seckill:compensated:{messageId}
```

记录补偿状态，并设置 7 天过期时间。

这样可以避免同一消息在有效期内重复补偿库存。

注意：该实现属于教学项目中的补偿方案，Redis 补偿记录过期后仍存在重复补偿风险，生产环境需要持久化补偿记录及对账机制。

## 6. 数据库设计

项目目前包含六张主要业务及消息记录表。

| 表名 | 说明 |
|---|---|
| seckill_user | 用户表 |
| product | 商品表 |
| seckill_activity | 秒杀活动表 |
| seckill_activity_product | 活动商品关联表 |
| seckill_order | 秒杀订单表 |
| mq_message_log | MQ 消息处理记录表 |

### 6.1 库存设计

项目区分商品库存与活动库存：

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

通过区分商品库存和活动库存，支持后续多个活动之间的库存分配。

## 7. 项目结构

```text
seckill-system/
│
├── src/
│   ├── main/
│   │   ├── java/com/example/seckillsystem/
│   │   │
│   │   ├── config/
│   │   │   ├── RabbitMQConfig.java
│   │   │   └── RabbitMQCallbackConfig.java
│   │   │
│   │   ├── consumer/
│   │   │   ├── RabbitMQConsumer.java
│   │   │   └── SeckillMessageConsumer.java
│   │   │
│   │   ├── controller/
│   │   │   ├── RabbitMQTestController.java
│   │   │   └── ...
│   │   │
│   │   ├── entity/
│   │   │   ├── MqMessageLog.java
│   │   │   └── ...
│   │   │
│   │   ├── exception/
│   │   │   ├── BusinessException.java
│   │   │   └── MessageSendUncertainException.java
│   │   │
│   │   ├── mapper/
│   │   │   └── MqMessageLogMapper.java
│   │   │
│   │   ├── message/
│   │   │   └── SeckillMessage.java
│   │   │
│   │   ├── producer/
│   │   │   └── SeckillMessageProducer.java
│   │   │
│   │   ├── service/
│   │   │   ├── MqMessageLogService.java
│   │   │   ├── MqMessageLogServiceImpl.java
│   │   │   ├── RedisService.java
│   │   │   ├── RedisServiceImpl.java
│   │   │   ├── SeckillOrderAsyncService.java
│   │   │   ├── SeckillOrderAsyncServiceImpl.java
│   │   │   ├── SeckillOrderDbService.java
│   │   │   ├── SeckillOrderDbServiceImpl.java
│   │   │   └── ...
│   │   │
│   │   └── resources/
│   │       └── application.yml
│   │
│   └── test/
│
├── sql/
│   └── init.sql
│
├── pom.xml
├── .gitignore
└── README.md
```

### 主要目录说明

| 目录 | 职责 |
|---|---|
| config | RabbitMQ 等基础配置 |
| controller | HTTP 接口入口 |
| consumer | RabbitMQ 消费者 |
| producer | RabbitMQ 消息生产者 |
| entity | 数据库实体 |
| exception | 自定义业务异常 |
| mapper | MyBatis 数据访问层 |
| message | MQ 消息对象 |
| service | 业务逻辑层 |
| resources | Spring Boot 配置 |
| sql | 数据库初始化脚本 |

## 8. 主要接口

### 8.1 商品接口

基础 CRUD：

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

### 8.4 Redis 测试接口

```http
POST   /api/redis/set?key=username&value=test_user
GET    /api/redis/get?key=username
DELETE /api/redis/delete?key=username
```

Redis 库存预热：

```http
POST /api/redis/stock/init?activityProductId=2
```

### 8.5 RabbitMQ 测试接口

```http
POST /api/rabbitmq/send?message=hello_rabbitmq
```

说明：以上接口是当前开发阶段的接口说明，实际参数和响应结构以 Controller 实现为准。

## 9. 环境搭建与启动

### 9.1 环境要求

- JDK 25
- Maven 3.9+
- MySQL 9.x
- Redis
- RabbitMQ

### 9.2 克隆项目

```bash
git clone https://github.com/ztsuz788-ui/seckill-system.git

cd seckill-system
```

### 9.3 初始化 MySQL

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

### 9.4 配置数据库密码

项目配置文件使用环境变量：

```yaml
spring:
  datasource:
    username: root
    password: ${DB_PASSWORD}
```

启动前配置环境变量：

```bash
export DB_PASSWORD='你的MySQL密码'
```

不要将真实数据库密码提交到 GitHub。

### 9.5 启动 Redis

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

### 9.6 启动 RabbitMQ

安装并启动：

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

本机默认开发环境可使用：

```text
Username: guest
Password: guest
```

### 9.7 启动 Spring Boot

在 IDEA 中打开项目，等待 Maven 依赖加载完成。

配置运行环境变量：

```text
DB_PASSWORD=你的MySQL密码
```

启动 Spring Boot 主程序。

## 10. 并发测试与验证

项目使用 Apifox 对 Redis Lua 库存扣减和异步秒杀业务进行并发测试。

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
- 没有发生超卖。

### 10.2 RabbitMQ 异步秒杀并发测试

测试场景：

- 活动商品初始剩余库存：17
- 测试用户：20 个
- 并发虚拟用户数：20
- 测试时长：1 分钟
- 使用 Apifox CSV 参数化用户 ID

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
- 由于测试持续 1 分钟，虚拟用户可能重复发起请求，因此实际请求数不等于用户数。

本次测试验证了：

1. Redis Lua 库存扣减没有超卖。
2. MySQL 活动库存与 Redis 库存最终一致。
3. 同一用户不能重复购买同一活动商品。
4. 成功订单均对应不同用户。
5. 消息处理成功后，数据库消息状态正确更新。

**注意：以上数据为本地开发环境下的 Apifox 测试结果，不代表生产环境的性能指标。**

## 11. 已知问题与后续优化

当前项目已经实现秒杀核心业务链路，但距离生产级系统仍有一定差距。

后续计划：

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

### 11.4 系统功能完善

- 实现用户登录与身份认证。
- 从认证主体获取用户身份，避免客户端任意指定 userId。
- 完善订单状态流转。
- 增加支付和订单超时处理。
- 完成 Vue 3 前端页面。
- 实现前后端联调。

### 11.5 部署与性能优化

- 使用 Docker 部署应用及中间件。
- 使用 JMeter 进行更系统的压力测试。
- 分析线程池、数据库连接池和 MQ 消费者配置。
- 增加日志、监控和异常告警。

## 12. 项目学习目标

通过本项目重点掌握：

- Spring Boot 分层架构与业务开发。
- MyBatis 数据库访问。
- MySQL 事务与唯一索引。
- Redis 缓存设计。
- Lua 脚本与原子操作。
- RabbitMQ 消息发送与消费。
- Publisher Confirm、Return 与 Consumer ACK。
- 消息幂等与库存补偿。
- 并发测试与业务一致性验证。
- Git 版本管理。

---

## 13. 项目状态

| 模块 | 状态 |
|---|---|
| 商品 CRUD | ✅ 已完成 |
| 秒杀活动 CRUD | ✅ 已完成 |
| 活动商品管理 | ✅ 已完成 |
| 基础订单业务 | ✅ 已完成 |
| Redis 库存缓存 | ✅ 已完成 |
| Lua 原子扣减 | ✅ 已完成 |
| RabbitMQ 消息发送 | ✅ 已完成 |
| RabbitMQ 消息消费 | ✅ 已完成 |
| Publisher Confirm / Return | ✅ 已完成 |
| Consumer Manual ACK | ✅ 已完成 |
| 消息消费幂等 | ✅ 已完成基础实现 |
| Redis 库存补偿 | ✅ 已完成基础实现 |
| 并发秒杀测试 | ✅ 已完成 |
| Vue 3 前端 | ⏳ 待开发 |
| 用户认证 | ⏳ 待开发 |
| Docker 部署 | ⏳ 待开发 |
| JMeter 压测 | ⏳ 待开发 |

---

**Author:** zuhao zhang

**Project:** Seckill System

**Backend:** Java / Spring Boot / MySQL / Redis / RabbitMQ