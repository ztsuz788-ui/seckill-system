USE seckill;

-- =========================================
-- 1. 用户表
-- =========================================

CREATE TABLE seckill_user (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                              username VARCHAR(64) NOT NULL UNIQUE COMMENT '用户名',
                              password VARCHAR(255) NOT NULL COMMENT '加密后的密码',
                              nickname VARCHAR(64) COMMENT '用户昵称',
                              status TINYINT NOT NULL DEFAULT 1 COMMENT '用户状态：1正常，0禁用',
                              created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';


-- =========================================
-- 2. 商品表
-- =========================================

CREATE TABLE product (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
                         name VARCHAR(128) NOT NULL COMMENT '商品名称',
                         description VARCHAR(500) COMMENT '商品描述',
                         original_price DECIMAL(10,2) NOT NULL COMMENT '商品原价',
                         total_stock INT NOT NULL DEFAULT 0 COMMENT '商品当前总库存',
                         available_stock INT NOT NULL DEFAULT 0 COMMENT '未分配给秒杀活动的库存',
                         status TINYINT NOT NULL DEFAULT 1 COMMENT '商品状态：1上架，0下架',
                         created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';


-- =========================================
-- 3. 秒杀活动表
-- =========================================

CREATE TABLE seckill_activity (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
                                  title VARCHAR(128) NOT NULL COMMENT '活动名称',
                                  start_time DATETIME NOT NULL COMMENT '活动开始时间',
                                  end_time DATETIME NOT NULL COMMENT '活动结束时间',
                                  status TINYINT NOT NULL DEFAULT 0 COMMENT '活动状态：0未开始，1进行中，2已结束',
                                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

                                  INDEX idx_status_time (status, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';


-- =========================================
-- 4. 活动商品关联表
-- =========================================

CREATE TABLE seckill_activity_product (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                                          activity_id BIGINT NOT NULL COMMENT '秒杀活动ID',
                                          product_id BIGINT NOT NULL COMMENT '商品ID',
                                          seckill_price DECIMAL(10,2) NOT NULL COMMENT '秒杀价格',
                                          total_stock INT NOT NULL COMMENT '活动初始分配库存',
                                          available_stock INT NOT NULL COMMENT '活动剩余库存',
                                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

                                          UNIQUE KEY uk_activity_product (activity_id, product_id),
                                          INDEX idx_product_id (product_id),

                                          CONSTRAINT fk_activity_product_activity
                                              FOREIGN KEY (activity_id)
                                                  REFERENCES seckill_activity(id),

                                          CONSTRAINT fk_activity_product_product
                                              FOREIGN KEY (product_id)
                                                  REFERENCES product(id)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动商品关联表';


-- =========================================
-- 5. 秒杀订单表
-- =========================================

CREATE TABLE seckill_order (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单主键',
                               order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
                               user_id BIGINT NOT NULL COMMENT '下单用户ID',
                               activity_product_id BIGINT NOT NULL COMMENT '活动商品关联ID',
                               seckill_price DECIMAL(10,2) NOT NULL COMMENT '下单时的秒杀价格快照',
                               quantity INT NOT NULL DEFAULT 1 COMMENT '购买数量',
                               status TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0待支付，1已支付，2已取消',
                               created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '订单创建时间',
                               paid_at DATETIME DEFAULT NULL COMMENT '支付时间',

                               CONSTRAINT uk_order_no UNIQUE (order_no),

                               CONSTRAINT uk_user_activity_product
                                   UNIQUE (user_id, activity_product_id),

                               CONSTRAINT fk_order_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES seckill_user(id),

                               CONSTRAINT fk_order_activity_product
                                   FOREIGN KEY (activity_product_id)
                                       REFERENCES seckill_activity_product(id)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单表';

CREATE TABLE mq_message_log (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',

                                message_id VARCHAR(64) NOT NULL COMMENT '消息唯一ID',

                                message_type VARCHAR(50) NOT NULL COMMENT '消息类型',

                                status TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态：0处理中，1成功',

                                created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

                                processed_at DATETIME DEFAULT NULL COMMENT '处理完成时间',

                                UNIQUE KEY uk_message_id (message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MQ消息处理记录表';

ALTER TABLE product
    ADD COLUMN image VARCHAR(500) DEFAULT NULL COMMENT '商品图片地址';