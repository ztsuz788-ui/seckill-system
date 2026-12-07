一、整个项目分为 10 个阶段
阶段	主要任务	核心学习内容
① 数据库设计	创建五张核心业务表	MySQL、表关系、索引、外键、约束
② 后端基础搭建	创建分层结构、配置 MyBatis	Spring Boot、Entity、Mapper、Service、Controller
③ 基础业务开发	用户、商品、活动的 CRUD	RESTful API、MyBatis、参数校验
④ 前后端联调	Vue 页面、Axios 请求、展示数据	Vue 3、Element Plus、跨域
⑤ 秒杀核心业务	活动商品管理、库存预留、下单	事务、条件更新、并发控制
⑥ Redis 优化	缓存商品、活动、库存	缓存设计、缓存穿透、击穿、雪崩
⑦ Lua 原子操作	Redis 原子扣减库存	Lua、原子性、超卖与重复请求
⑧ RabbitMQ 异步下单	秒杀请求进入消息队列，异步创建订单	消息生产者、消费者、削峰填谷
⑨ 数据一致性优化	解决消息丢失、重复消费、库存与订单不一致	消息确认、幂等、补偿机制、事务
⑩ 部署与压力测试	Docker 部署、JMeter 压测	Linux、Docker、JMeter、性能分析

seckill-system/
│
├── backend/                         # Java 后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/seckill/
│   │   │   │   │
│   │   │   │   ├── SeckillApplication.java
│   │   │   │   │
│   │   │   │   ├── common/           # 公共模块
│   │   │   │   │   ├── Result.java
│   │   │   │   │   ├── ResultCode.java
│   │   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │   │
│   │   │   │   ├── config/           # 配置模块
│   │   │   │   │   ├── MyBatisPlusConfig.java
│   │   │   │   │   ├── RedisConfig.java
│   │   │   │   │   └── RabbitMQConfig.java
│   │   │   │   │
│   │   │   │   ├── entity/           # 数据库实体
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Product.java
│   │   │   │   │   ├── SeckillActivity.java
│   │   │   │   │   └── Order.java
│   │   │   │   │
│   │   │   │   ├── dto/              # 接收前端参数
│   │   │   │   │   ├── LoginDTO.java
│   │   │   │   │   └── SeckillRequestDTO.java
│   │   │   │   │
│   │   │   │   ├── vo/               # 返回前端的数据
│   │   │   │   │   ├── UserVO.java
│   │   │   │   │   ├── ProductVO.java
│   │   │   │   │   └── OrderVO.java
│   │   │   │   │
│   │   │   │   ├── controller/       # 接口层
│   │   │   │   │   ├── UserController.java
│   │   │   │   │   ├── ProductController.java
│   │   │   │   │   ├── SeckillController.java
│   │   │   │   │   └── OrderController.java
│   │   │   │   │
│   │   │   │   ├── service/          # 业务逻辑层
│   │   │   │   │   ├── UserService.java
│   │   │   │   │   ├── ProductService.java
│   │   │   │   │   ├── SeckillService.java
│   │   │   │   │   └── OrderService.java
│   │   │   │   │
│   │   │   │   ├── service/impl/     # 业务实现
│   │   │   │   │   ├── UserServiceImpl.java
│   │   │   │   │   ├── ProductServiceImpl.java
│   │   │   │   │   ├── SeckillServiceImpl.java
│   │   │   │   │   └── OrderServiceImpl.java
│   │   │   │   │
│   │   │   │   ├── mapper/           # 数据库访问
│   │   │   │   │   ├── UserMapper.java
│   │   │   │   │   ├── ProductMapper.java
│   │   │   │   │   ├── SeckillActivityMapper.java
│   │   │   │   │   └── OrderMapper.java
│   │   │   │   │
│   │   │   │   ├── redis/            # Redis相关
│   │   │   │   │   ├── RedisService.java
│   │   │   │   │   └── SeckillLuaService.java
│   │   │   │   │
│   │   │   │   ├── mq/               # RabbitMQ相关
│   │   │   │   │   ├── SeckillMessage.java
│   │   │   │   │   ├── SeckillProducer.java
│   │   │   │   │   └── SeckillConsumer.java
│   │   │   │   │
│   │   │   │   ├── security/         # 身份认证
│   │   │   │   │   └── JwtService.java
│   │   │   │   │
│   │   │   │   └── exception/        # 自定义异常
│   │   │   │       └── BusinessException.java
│   │   │   │
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── mapper/
│   │   │       └── lua/
│   │   │           └── seckill.lua
│   │   │
│   │   └── test/
│   │
│   └── pom.xml
│
├── frontend/                        # Vue前端
│   ├── src/
│   │   ├── api/                     # 后端接口
│   │   │   ├── request.js
│   │   │   ├── user.js
│   │   │   ├── product.js
│   │   │   ├── seckill.js
│   │   │   └── order.js
│   │   │
│   │   ├── assets/                  # 静态资源
│   │   ├── components/              # 公共组件
│   │   │   ├── ProductCard.vue
│   │   │   └── Navbar.vue
│   │   │
│   │   ├── views/                   # 页面
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   ├── Home.vue
│   │   │   ├── ProductDetail.vue
│   │   │   ├── Seckill.vue
│   │   │   └── OrderList.vue
│   │   │
│   │   ├── router/
│   │   │   └── index.js
│   │   │
│   │   ├── stores/
│   │   │   └── user.js
│   │   │
│   │   ├── App.vue
│   │   └── main.js
│   │
│   └── package.json
│
├── database/
│   ├── schema.sql
│   └── test-data.sql
│
├── docker/
│   └── docker-compose.yml
│
├── docs/
│   ├── architecture.md
│   ├── database-design.md
│   └── api-documentation.md
│
└── README.md