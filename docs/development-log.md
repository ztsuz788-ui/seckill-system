# Java 秒杀系统页面访问与部署说明

## 1. 项目基本架构

项目采用前后端分离架构，主要技术栈如下：

| 模块 | 技术 |
|---|---|
| 前端 | Vue 3 + Element Plus |
| 后端 | Spring Boot |
| 数据访问 | MyBatis |
| 数据库 | MySQL |
| 缓存 | Redis |
| 消息队列 | RabbitMQ |
| Web 服务 | Nginx |
| 容器化 | Docker + Docker Compose |
| 部署环境 | 阿里云 ECS + Ubuntu |

前端通过浏览器访问，后端通过 REST API 提供数据和业务处理能力。

项目支持本地开发和云服务器部署两种运行方式。

### 1.1 本地开发环境

- 前端地址：以 Vite 启动终端显示的地址为准。
- 后端地址：`http://localhost:8080`

### 1.2 云服务器环境

- 部署平台：阿里云 ECS
- 操作系统：Ubuntu 22.04
- 服务器配置：2 核 CPU、8GB 内存
- 公网访问地址：`http://8.137.19.107`
- 前端入口：`http://8.137.19.107`
- 后端 API：通过 Nginx 反向代理访问 `/api/`

云服务器通过 Docker Compose 统一管理前后端及其依赖服务。

---

## 2. 普通用户页面

| 页面 | 路由 | 功能 |
|---|---|---|
| 登录页面 | `/login` | 用户登录 |
| 商品列表 | `/products` | 浏览商品、查看商品库存 |
| 商品详情 | `/products/:id` | 查看商品详情和秒杀活动 |
| 订单列表 | `/orders` | 查看当前用户的订单 |
| 订单详情 | `/orders/:id` | 查看订单具体信息 |

### 页面访问示例

商品列表：

`/products`

商品详情：

`/products/1`

订单列表：

`/orders`

订单详情：

`/orders/5732`

其中商品 ID 和订单 ID 应替换为数据库中实际存在的记录。

---

## 3. 管理端页面

管理端主要用于商品和秒杀活动的配置。

| 页面 | 路由 | 功能 |
|---|---|---|
| 管理端入口 | `/admin` | 管理端首页 |
| 商品管理 | `/admin/products` | 商品新增、编辑、上下架、图片上传 |
| 活动管理 | `/admin/activities` | 秒杀活动新增、编辑和管理 |
| 活动商品管理 | `/admin/activity-products` | 关联秒杀活动与商品 |

注意：上述管理端子路由需要与当前 `router/index.js` 配置保持一致。

### 3.1 商品管理

访问：

`/admin/products`

主要操作：

1. 新增商品。
2. 编辑商品信息。
3. 上传商品图片。
4. 修改商品上架状态。
5. 查看商品库存。

### 3.2 秒杀活动管理

访问：

`/admin/activities`

主要操作：

1. 创建秒杀活动。
2. 设置活动开始时间和结束时间。
3. 配置活动库存。
4. 管理活动状态。

### 3.3 活动商品关联

访问：

`/admin/activity-products`

主要操作：

1. 选择秒杀活动。
2. 选择商品。
3. 设置秒杀价格。
4. 设置活动商品库存。
5. 建立活动与商品之间的关联关系。

---

## 4. 核心业务操作流程

### 4.1 商品管理

访问商品管理页面：

`/admin/products`

主要操作：

1. 创建商品。
2. 设置商品名称、价格和库存。
3. 上传商品图片。
4. 设置商品上下架状态。

### 4.2 秒杀活动管理

访问活动管理页面：

`/admin/activities`

主要操作：

1. 创建秒杀活动。
2. 设置活动开始时间。
3. 设置活动结束时间。
4. 管理活动状态。

### 4.3 活动商品关联

访问：

`/admin/activity-products`

主要操作：

1. 选择活动。
2. 选择商品。
3. 设置秒杀价格。
4. 设置活动库存。
5. 保存关联关系。

### 4.4 用户秒杀流程

访问商品列表：

`/products`

业务流程：

1. 用户浏览商品。
2. 点击商品进入详情页面。
3. 查看商品关联的秒杀活动。
4. 点击立即秒杀。
5. 前端提交异步秒杀请求。
6. Redis Lua 脚本执行库存扣减。
7. RabbitMQ 异步传递下单消息。
8. 消费者创建订单。
9. 前端轮询消息状态。
10. 页面展示秒杀成功、失败或人工核查结果。

### 4.5 订单查询

访问：

`/orders`

用户可以查看订单列表，进入订单详情，并执行已有的取消订单操作。

---

## 5. 项目核心技术

| 技术 | 主要用途 |
|---|---|
| Spring Boot | 后端业务接口 |
| MyBatis | 数据库访问 |
| MySQL | 商品、活动、订单等持久化数据 |
| Redis | 秒杀库存缓存 |
| Lua | 保证库存扣减操作的原子性 |
| RabbitMQ | 异步下单 |
| Vue 3 | 前端页面 |
| Element Plus | 前端组件 |
| Axios | 前后端 HTTP 通信 |
| Nginx | 静态资源服务、反向代理 |
| Docker | 应用和中间件容器化 |
| Docker Compose | 多容器统一编排 |
| JMeter | 并发压力测试 |

---

## 6. 云服务器部署记录

### 6.1 服务器环境

项目部署在阿里云 ECS：

- 操作系统：Ubuntu 22.04
- CPU：2 核
- 内存：8GB
- Docker Engine
- Docker Compose

通过 SSH 连接服务器：

```bash
ssh root@8.137.19.107
```

项目部署目录：

```text
/opt/seckill
```

### 6.2 Docker 容器架构

使用 Docker Compose 管理五个容器：

| 容器 | 镜像/服务 | 主要作用 |
|---|---|---|
| seckill-frontend | Nginx | Vue 前端静态资源及反向代理 |
| seckill-backend | Spring Boot | 后端业务服务 |
| seckill-mysql | MySQL 8.4 | 关系型数据库 |
| seckill-redis | Redis 7 | 缓存和秒杀库存 |
| seckill-rabbitmq | RabbitMQ 4 | 异步消息处理 |

### 6.3 部署过程

**第一步：构建镜像**

```bash
docker compose build
```

根据 Dockerfile 分别构建前端和后端镜像。

前端通过 npm 安装依赖并执行生产环境构建，后端使用已经打包的 Spring Boot JAR。

**第二步：启动容器**

```bash
docker compose up -d
```

使用 Docker Compose 后台启动所有服务。

**第三步：检查容器状态**

```bash
docker compose ps
```

确认 MySQL、Redis、RabbitMQ 健康状态正常，前后端容器正常运行。

**第四步：检查后端日志**

```bash
docker compose logs --tail=100 backend
```

确认 Spring Boot 成功启动，数据库及消息队列连接正常。

### 6.4 Nginx 反向代理

项目使用 Nginx 作为统一入口。

请求处理方式：

- `/`：返回 Vue 前端页面。
- `/api/`：转发至 Spring Boot 后端。
- `/uploads/`：访问后端上传资源。

外部用户只需要访问 ECS 公网 IP，不需要直接访问 MySQL、Redis、RabbitMQ 和 Spring Boot 的内部端口。

### 6.5 数据迁移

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
scp seckill_backup.sql root@8.137.19.107:/opt/seckill/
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

### 6.6 数据持久化

Docker Compose 为 MySQL、Redis 和 RabbitMQ 配置持久化 Volume。

容器重新创建时，数据不会因为普通的容器重建而自动丢失。

后端上传文件通过目录挂载保存到服务器文件系统。

---

## 7. 阿里云 ECS 启停与费用管理

### 7.1 是否需要一直运行？

如果希望项目随时可以通过公网访问，ECS 就需要保持运行。

但不需要一直打开 Mac，也不需要保持 SSH 连接。

只要 ECS 正常运行，Docker 容器就可以在服务器后台运行。

### 7.2 普通停机模式

普通停机后：

- ECS 实例停止运行。
- 网站无法访问。
- 计算资源仍然保留并继续收费。
- 系统盘、数据盘等资源继续保留。

适合短时间停止实例，但不希望回收计算资源的场景。

### 7.3 节省停机模式

节省停机模式下：

- CPU 和内存等计算资源被回收。
- 符合条件的计算资源费用暂停。
- 系统盘、数据盘等存储资源仍然收费。
- 固定公网 IP 等资源可能继续收费。
- 固定公网 IP 可能发生变化。
- 重新启动时可能因资源不足而启动失败。

如果需要降低暂时不用的 ECS 计算成本，可以考虑使用节省停机模式。

注意：停止实例不等于释放实例。不要误操作释放实例，以免造成数据丢失。

### 7.4 重新启动服务器

ECS 启动后，可以通过 SSH 连接：

```bash
ssh root@8.137.19.107
```

进入项目目录：

```bash
cd /opt/seckill
```

检查容器：

```bash
docker compose ps
```

如果容器没有正常运行，可以执行：

```bash
docker compose up -d
```

然后重新检查：

```bash
docker compose ps
```

如果公网 IP 发生变化，需要同步更新访问地址。

---

## 8. 当前部署验收情况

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
| 商品及管理页面验证 | 已完成 |

---

## 9. 后续开发计划

### 第一部分：秒杀业务验证

重点检查：

- Redis 库存预热。
- Lua 原子扣减。
- RabbitMQ 消息发送与消费。
- MySQL 订单创建。
- Redis 库存与 MySQL 库存的一致性。
- 异常情况下的消息处理与库存恢复。

### 第二部分：压力测试

使用 JMeter 对秒杀接口进行压力测试。

重点关注：

- 并发请求处理能力。
- QPS 和 TPS。
- 平均响应时间。
- P95、P99 响应时间。
- HTTP 错误率。
- 实际订单创建数量。
- 是否出现超卖。
- Redis 库存与 MySQL 订单数据的一致性。

### 第三部分：部署完善

- 检查生产环境 Spring Security 配置。
- 检查 JWT 认证配置。
- 配置 HTTPS。
- 检查图片上传和持久化。
- 完善日志和异常处理。
- 整理部署及运维说明。

### 第四部分：项目成果整理

整理：

- 项目架构图。
- 秒杀业务流程图。
- 核心技术实现说明。
- JMeter 测试报告。
- 项目部署说明。
- 面试项目介绍。