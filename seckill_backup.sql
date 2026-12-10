-- MySQL dump 10.13  Distrib 9.6.0, for macos15 (arm64)
--
-- Host: localhost    Database: seckill
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `mq_message_log`
--

DROP TABLE IF EXISTS `mq_message_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mq_message_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `message_id` varchar(64) NOT NULL COMMENT '消息唯一ID',
  `message_type` varchar(50) NOT NULL COMMENT '消息类型',
  `user_id` bigint DEFAULT NULL COMMENT '消息所属用户ID',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '处理状态：0处理中，1成功',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `processed_at` datetime DEFAULT NULL COMMENT '处理完成时间',
  `failure_reason` varchar(500) DEFAULT NULL COMMENT '消息处理失败原因',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_message_id` (`message_id`)
) ENGINE=InnoDB AUTO_INCREMENT=545 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='MQ消息处理记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mq_message_log`
--

LOCK TABLES `mq_message_log` WRITE;
/*!40000 ALTER TABLE `mq_message_log` DISABLE KEYS */;
INSERT INTO `mq_message_log` VALUES (1,'d4737f06-d097-4015-b3b2-06b97bb8bcfc','SECKILL_ORDER',NULL,1,'2026-12-08 17:36:22','2026-12-08 17:36:22',NULL),(4,'eb5f69cd-dc23-42b3-8287-92a645fc3f0f','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(5,'16bfb37f-dcec-4451-bdcb-6f589b0145ee','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(7,'77bc2c9d-001b-4a01-9bef-ec8a33e9f227','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(10,'723e99d0-c070-414c-aa8b-a99785742667','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(15,'228d61b7-14c8-4212-b681-8b7e446bec66','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(20,'e16310d5-a27a-4ea0-891f-3f87a2b7dfa5','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(21,'d4414d68-857d-43bf-8bf2-78370344be5e','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(26,'ae15f2f0-90a2-47e2-89d2-db1c4c00e83c','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(29,'d39f9323-ec73-4f2b-9e88-a90028fe5815','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(30,'09fe3a15-0eb4-4451-8f0c-40e71814baef','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:30','2026-12-08 18:11:30',NULL),(395,'b228dade-00b8-4adb-b07e-fda32b86fc73','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:52','2026-12-08 18:11:52',NULL),(406,'27147ee3-382d-4784-a1f1-92732fe59c40','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:53','2026-12-08 18:11:53',NULL),(452,'9be756bb-6a06-4607-b240-d46c6a7cbe40','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:57','2026-12-08 18:11:57',NULL),(467,'313cac70-1a69-43c2-8f89-439933fd387e','SECKILL_ORDER',NULL,1,'2026-12-08 18:11:59','2026-12-08 18:11:59',NULL),(482,'15c5c62b-8b92-43d0-b756-c91550088255','SECKILL_ORDER',NULL,1,'2026-12-08 18:12:01','2026-12-08 18:12:01',NULL),(494,'0027a62a-dc93-43d5-9cf8-fa62d50808b0','SECKILL_ORDER',NULL,1,'2026-12-08 18:12:03','2026-12-08 18:12:03',NULL),(517,'7dfb4339-2e70-433d-98e3-31d103649c24','SECKILL_ORDER',NULL,1,'2026-12-08 18:12:24','2026-12-08 18:12:24',NULL),(519,'abb656f2-de48-4fa2-84cc-e406624855f0','SECKILL_ORDER',NULL,1,'2026-12-08 18:41:59','2026-12-08 18:41:59',NULL),(520,'5b781d69-4bd4-484b-8b77-ee6b2e4e04aa','SECKILL_ORDER',NULL,1,'2026-12-08 20:11:34','2026-12-08 20:11:34',NULL),(521,'60d76697-c2f2-4684-8ed6-5f5ae2585442','SECKILL_ORDER',36,1,'2026-12-09 22:40:15','2026-12-09 22:40:15',NULL),(523,'61b158c8-ffb9-4503-9309-f506602f2081','SECKILL_ORDER',36,2,'2026-12-09 23:17:12','2026-12-09 23:17:12','你已经参加过该商品的秒杀，不能重复下单'),(524,'0b554522-68a9-4e5d-9c73-a541d9ffc0bc','SECKILL_ORDER',36,2,'2026-12-09 23:17:20','2026-12-09 23:17:20','你已经参加过该商品的秒杀，不能重复下单'),(525,'eae24a41-6497-404d-8209-1c7b54ebd559','SECKILL_ORDER',36,1,'2026-12-09 23:34:44','2026-12-09 23:34:44',NULL),(526,'1aea7c99-d899-4450-9b2d-eb9e4151266d','SECKILL_ORDER',36,1,'2026-12-09 23:52:19','2026-12-09 23:52:19',NULL),(527,'32458e8f-df32-4b0c-a446-7d28e494e413','SECKILL_ORDER',4,1,'2026-12-10 17:01:33','2026-12-10 17:01:33',NULL),(528,'49467930-9e32-4cf5-953a-5a3093209d75','SECKILL_ORDER',5,1,'2026-12-10 17:12:04','2026-12-10 17:12:04',NULL),(529,'f6261d06-b1ed-4863-90aa-2032fa7a3e74','SECKILL_ORDER',6,1,'2026-12-10 17:12:04','2026-12-10 17:12:04',NULL),(530,'cd8330c6-3b0d-437c-b5f1-0107458c5fc5','SECKILL_ORDER',7,1,'2026-12-10 17:12:05','2026-12-10 17:12:05',NULL),(531,'43d305f1-6358-4d35-8a23-c03c8b4aec24','SECKILL_ORDER',8,1,'2026-12-10 17:12:05','2026-12-10 17:12:05',NULL),(532,'742cca66-13b8-40d2-bacd-d0ed7d462643','SECKILL_ORDER',9,1,'2026-12-10 17:12:06','2026-12-10 17:12:06',NULL),(533,'e4500776-c802-48bb-a9ef-36490c5fc197','SECKILL_ORDER',10,1,'2026-12-10 17:12:06','2026-12-10 17:12:06',NULL),(534,'3165cc03-29a9-42aa-b064-053f0e458aa8','SECKILL_ORDER',11,1,'2026-12-10 17:12:07','2026-12-10 17:12:07',NULL),(535,'232d0538-6d9a-4e5f-84c3-86106a4ef5a1','SECKILL_ORDER',12,1,'2026-12-10 17:12:07','2026-12-10 17:12:07',NULL),(536,'cd501b12-f02c-4177-bdb1-05732da3a1a6','SECKILL_ORDER',13,1,'2026-12-10 17:12:08','2026-12-10 17:12:08',NULL),(537,'cc6fc05e-7625-4a8c-90a6-aaa7cc49859e','SECKILL_ORDER',12,2,'2026-12-10 17:50:04','2026-12-10 17:50:04','你已经参加过该商品的秒杀，不能重复下单'),(538,'f05711bf-57e1-4139-a9d3-90760fb14fbd','SECKILL_ORDER',9,1,'2026-12-10 17:50:04','2026-12-10 17:50:04',NULL),(539,'164c00de-b304-4069-8533-caf36d0f4344','SECKILL_ORDER',7,1,'2026-12-10 17:50:04','2026-12-10 17:50:04',NULL),(540,'643ffc45-008d-42bb-acc5-0d41486bad57','SECKILL_ORDER',12,1,'2026-12-10 17:50:04','2026-12-10 17:50:04',NULL),(541,'92a909ee-fee1-46c0-8419-134c080f182b','SECKILL_ORDER',9,2,'2026-12-10 17:50:05','2026-12-10 17:50:05','你已经参加过该商品的秒杀，不能重复下单'),(542,'070d36e6-dfcd-47c8-a15a-7e54cadd281f','SECKILL_ORDER',13,1,'2026-12-10 17:50:05','2026-12-10 17:50:05',NULL),(543,'7e1650f8-5e76-4d7e-8492-639fd19630e4','SECKILL_ORDER',5,1,'2026-12-10 18:17:51','2026-12-10 18:17:51',NULL),(544,'371f697b-dded-4b49-b2a0-26fd9265f49a','SECKILL_ORDER',12,1,'2026-12-10 18:17:51','2026-12-10 18:17:51',NULL);
/*!40000 ALTER TABLE `mq_message_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product`
--

DROP TABLE IF EXISTS `product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品id',
  `name` varchar(128) NOT NULL COMMENT '商品名称',
  `description` varchar(500) DEFAULT NULL COMMENT '商品描述',
  `original_price` decimal(10,2) NOT NULL COMMENT '商品原价',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '商品状态: 1上架 0下架',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `total_stock` int NOT NULL DEFAULT '0' COMMENT '商品当前总库存',
  `available_stock` int NOT NULL DEFAULT '0' COMMENT '未分配给秒杀活动的库存',
  `image` varchar(500) DEFAULT NULL COMMENT '商品图片地址',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product`
--

LOCK TABLES `product` WRITE;
/*!40000 ALTER TABLE `product` DISABLE KEYS */;
INSERT INTO `product` VALUES (1,'测试商品A','用于测试商品查询接口',199.00,1,'2026-12-07 16:45:53',100,0,NULL),(2,'测试商品B','用于测试商品查询接口',299.00,1,'2026-12-07 16:45:53',54,29,NULL),(4,'消息权限测试商品','专门用于测试MQ消息查询权限',99.00,1,'2026-12-08 20:33:36',10,0,NULL),(5,'自动预热测试商品','用于测试创建活动商品后自动初始化Redis库存',199.00,1,'2026-12-08 20:51:14',10,0,NULL),(6,'自动预热测试商品5','用于验证活动商品创建后自动初始化Redis库存',199.00,1,'2026-12-08 20:59:06',10,0,NULL),(7,'巴塞罗熊背包','可爱的小熊背包🐻',520.00,1,'2026-12-09 23:27:11',10,5,'/uploads/7f9fa64f-6efc-4e2f-b572-706f38ee0884.jpeg'),(8,'小鸭包','蜜桃喜欢的小鸭鸭包',99.00,1,'2026-12-10 18:15:08',100,98,'/uploads/5976d678-c45e-4ccf-8365-f3ea87cdc9b7.webp');
/*!40000 ALTER TABLE `product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seckill_activity`
--

DROP TABLE IF EXISTS `seckill_activity`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `seckill_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `title` varchar(128) NOT NULL COMMENT '活动名称',
  `start_time` datetime NOT NULL COMMENT '活动开始时间',
  `end_time` datetime NOT NULL COMMENT '活动结束时间',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '活动状态：0未开始，1进行中，2已结束',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_time` (`status`,`start_time`,`end_time`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='秒杀活动表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seckill_activity`
--

LOCK TABLES `seckill_activity` WRITE;
/*!40000 ALTER TABLE `seckill_activity` DISABLE KEYS */;
INSERT INTO `seckill_activity` VALUES (1,'双十二限时秒杀活动','2026-12-07 20:00:00','2026-12-07 22:00:00',1,'2026-12-07 19:21:17'),(2,'圣诞节特惠秒杀活动','2026-12-08 15:18:47','2026-12-09 15:18:47',1,'2026-12-07 19:21:17'),(4,'消息权限测试活动','2026-12-08 20:00:00','2026-12-09 15:18:47',1,'2026-12-08 20:34:07'),(5,'Redis自动预热测试活动','2026-12-09 15:00:00','2026-12-10 15:00:00',0,'2026-12-08 20:51:36'),(6,'Redis自动预热测试活动5','2026-12-08 22:00:00','2026-12-10 23:59:59',1,'2026-12-08 20:59:16'),(7,'新增活动关联测试','2026-12-09 00:00:00','2026-12-11 00:00:00',1,'2026-12-09 22:03:39'),(8,'小鸭包限时秒杀','2026-12-10 00:00:00','2026-12-12 00:00:00',1,'2026-12-10 18:15:41');
/*!40000 ALTER TABLE `seckill_activity` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seckill_activity_product`
--

DROP TABLE IF EXISTS `seckill_activity_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `seckill_activity_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` bigint NOT NULL COMMENT '秒杀活动ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `seckill_price` decimal(10,2) NOT NULL COMMENT '秒杀价格',
  `total_stock` int NOT NULL COMMENT '活动初始分配库存',
  `available_stock` int NOT NULL COMMENT '活动剩余库存',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_product` (`activity_id`,`product_id`),
  KEY `idx_product_id` (`product_id`),
  CONSTRAINT `fk_activity_product_activity` FOREIGN KEY (`activity_id`) REFERENCES `seckill_activity` (`id`),
  CONSTRAINT `fk_activity_product_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='秒杀活动商品关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seckill_activity_product`
--

LOCK TABLES `seckill_activity_product` WRITE;
/*!40000 ALTER TABLE `seckill_activity_product` DISABLE KEYS */;
INSERT INTO `seckill_activity_product` VALUES (1,1,1,99.00,100,99,'2026-12-07 20:31:59'),(2,2,2,79.00,22,1,'2026-12-08 15:18:32'),(3,4,4,79.00,10,10,'2026-12-08 20:35:51'),(4,5,5,99.00,10,10,'2026-12-08 20:52:14'),(5,6,6,99.00,10,0,'2026-12-08 21:01:43'),(6,7,2,99.80,1,0,'2026-12-09 22:06:06'),(7,7,7,13.14,5,0,'2026-12-09 23:33:11'),(8,8,8,9.90,2,0,'2026-12-10 18:16:18');
/*!40000 ALTER TABLE `seckill_activity_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seckill_order`
--

DROP TABLE IF EXISTS `seckill_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `seckill_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单主键',
  `order_no` varchar(64) NOT NULL COMMENT '订单编号',
  `user_id` bigint NOT NULL COMMENT '下单用户ID',
  `activity_product_id` bigint NOT NULL COMMENT '活动商品关联ID',
  `seckill_price` decimal(10,2) NOT NULL COMMENT '下单时的秒杀价格快照',
  `quantity` int NOT NULL DEFAULT '1' COMMENT '购买数量',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '订单状态：0待支付，1已支付，2已取消',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '订单创建时间',
  `paid_at` datetime DEFAULT NULL COMMENT '支付时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  UNIQUE KEY `uk_user_activity_product` (`user_id`,`activity_product_id`),
  KEY `fk_order_activity_product` (`activity_product_id`),
  CONSTRAINT `fk_order_activity_product` FOREIGN KEY (`activity_product_id`) REFERENCES `seckill_activity_product` (`id`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `seckill_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5756 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='秒杀订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seckill_order`
--

LOCK TABLES `seckill_order` WRITE;
/*!40000 ALTER TABLE `seckill_order` DISABLE KEYS */;
INSERT INTO `seckill_order` VALUES (1,'SK7a26efd33505432193d064aea43f2c49',1,1,99.00,1,0,'2026-12-07 21:04:02',NULL),(3,'SK1d502e6492924cd58e8f89db209f3b1e',2,2,79.00,1,2,'2026-12-08 15:21:08',NULL),(5,'SK7f3c3fc6e8ce4c959a7121a450ba9e78',3,2,79.00,1,0,'2026-12-08 15:36:19',NULL),(5213,'SK7f0bfab5c6664febb84d59d2003a450a',1,2,79.00,1,0,'2026-12-08 17:36:22',NULL),(5215,'SKf017f4cb52544e9fa5cd900de5258146',13,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5216,'SKcbc9ae58efb14db3af40c087cbe9a951',4,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5218,'SK6110a457dd854d5bb835d11268be019d',8,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5221,'SK408a91394d99428582d5661337d6e8a6',12,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5226,'SK2ff7c54b394b49c091b42a9faa34ef46',7,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5231,'SKbf87a59f28224fa780d33465e0733c27',9,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5232,'SK508535af928949358a985b61a28fadc5',5,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5237,'SK498c4e01d37643bf9b7d07a2decdd74f',10,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5240,'SKa4f339cba0f14fcf8e7ea67bbd18807d',11,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5241,'SK4e6a410c47044edbbb14508964dca44a',6,2,79.00,1,0,'2026-12-08 18:11:30',NULL),(5606,'SK4456224d67cb4ac6a9d53ca98760e0db',22,2,79.00,1,0,'2026-12-08 18:11:52',NULL),(5617,'SKe5fbec2ab6f4428d9a461c858e3f1c3f',18,2,79.00,1,0,'2026-12-08 18:11:53',NULL),(5663,'SKe39196a537374351b06d04ce8ae0025f',14,2,79.00,1,0,'2026-12-08 18:11:57',NULL),(5678,'SK2a614af238f64268adf31c3a256c72c9',21,2,79.00,1,0,'2026-12-08 18:11:59',NULL),(5693,'SK220ca52cef00426c9dd091106f037b4a',19,2,79.00,1,0,'2026-12-08 18:12:01',NULL),(5705,'SK14e4e9b6bcf34c5180c13692416c1975',23,2,79.00,1,0,'2026-12-08 18:12:03',NULL),(5728,'SKcc46bea8675a4f6ea7be7848b238e575',17,2,79.00,1,0,'2026-12-08 18:12:24',NULL),(5730,'SKda520e35d2c64384b2bb27ce326c2a77',15,2,79.00,1,0,'2026-12-08 18:41:59',NULL),(5731,'SK22403d9a73b340549e2a68584853cbfd',35,2,79.00,1,0,'2026-12-08 20:11:34',NULL),(5732,'SK544d1eb2959349c69bf1dc7d70ef7985',36,5,99.00,1,0,'2026-12-09 22:40:15',NULL),(5736,'SK76ccbc3801da40dc94f09f6da4508325',36,7,13.14,1,0,'2026-12-09 23:34:44',NULL),(5737,'SKee51cc10df42456996bba750f1e964c7',36,6,99.80,1,0,'2026-12-09 23:52:19',NULL),(5738,'SK3ec9f075fcc34ad59da3ff8a908cf2fc',4,5,99.00,1,2,'2026-12-10 17:01:33',NULL),(5739,'SK29217340c79a4026bd28391237e804ca',5,5,99.00,1,0,'2026-12-10 17:12:04',NULL),(5740,'SKe84d121ec8b04e438391fd51d5ee0355',6,5,99.00,1,0,'2026-12-10 17:12:04',NULL),(5741,'SK3025926a2e1a4b74b277f9d0207bde0c',7,5,99.00,1,0,'2026-12-10 17:12:05',NULL),(5742,'SK616e9b223f294363ba9f155d424a7a6e',8,5,99.00,1,0,'2026-12-10 17:12:05',NULL),(5743,'SK73c16f33b8f344488e23b03d4f07c48a',9,5,99.00,1,0,'2026-12-10 17:12:06',NULL),(5744,'SK3cdf3562580743e2804fda8575d8524d',10,5,99.00,1,0,'2026-12-10 17:12:06',NULL),(5745,'SK40e11339685849358cd807e45a471c24',11,5,99.00,1,0,'2026-12-10 17:12:07',NULL),(5746,'SK1139707ce2324912b751cac1d5edcaca',12,5,99.00,1,0,'2026-12-10 17:12:07',NULL),(5747,'SK3ffe7d2df8154c09a7d4c39f2c3f4054',13,5,99.00,1,0,'2026-12-10 17:12:08',NULL),(5748,'SK7528f16f3f484eabae130f3a366a5deb',7,7,13.14,1,0,'2026-12-10 17:50:04',NULL),(5749,'SK37f5f2086c834d3ab49ddf04317d88ec',9,7,13.14,1,0,'2026-12-10 17:50:04',NULL),(5750,'SK20b9da2403d646f1951e3dd28b2c323b',12,7,13.14,1,0,'2026-12-10 17:50:04',NULL),(5753,'SK0eb03f9c14934e68a13726a8dddac3dc',13,7,13.14,1,0,'2026-12-10 17:50:05',NULL),(5754,'SK14fc8f608e5f4263a1f8ab3fa03408b6',5,8,9.90,1,0,'2026-12-10 18:17:51',NULL),(5755,'SK49f236841855460b9bb5126985ef2f6e',12,8,9.90,1,0,'2026-12-10 18:17:51',NULL);
/*!40000 ALTER TABLE `seckill_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seckill_user`
--

DROP TABLE IF EXISTS `seckill_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `seckill_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(64) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '加密后的密码',
  `nickname` varchar(64) DEFAULT NULL COMMENT '用户昵称',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '用户状态: 1正常 0禁用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seckill_user`
--

LOCK TABLES `seckill_user` WRITE;
/*!40000 ALTER TABLE `seckill_user` DISABLE KEYS */;
INSERT INTO `seckill_user` VALUES (1,'test_user_01','$2a$10$JZusIBp65QDolKPeYxed5eJfK1ZCqPaHNbSAD/4158VBCBWyInbKi','测试用户01',1,'2026-12-07 21:00:25'),(2,'test_user_02','$2a$10$JZusIBp65QDolKPeYxed5eJfK1ZCqPaHNbSAD/4158VBCBWyInbKi','测试用户02',1,'2026-12-07 21:09:29'),(3,'test_user_03','$2a$10$JZusIBp65QDolKPeYxed5eJfK1ZCqPaHNbSAD/4158VBCBWyInbKi','测试用户03',1,'2026-12-08 15:34:09'),(4,'stress_user_01','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户01',1,'2026-12-08 17:58:00'),(5,'stress_user_02','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户02',1,'2026-12-08 17:58:00'),(6,'stress_user_03','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户03',1,'2026-12-08 17:58:00'),(7,'stress_user_04','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户04',1,'2026-12-08 17:58:00'),(8,'stress_user_05','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户05',1,'2026-12-08 17:58:00'),(9,'stress_user_06','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户06',1,'2026-12-08 17:58:00'),(10,'stress_user_07','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户07',1,'2026-12-08 17:58:00'),(11,'stress_user_08','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户08',1,'2026-12-08 17:58:00'),(12,'stress_user_09','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户09',1,'2026-12-08 17:58:00'),(13,'stress_user_10','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户10',1,'2026-12-08 17:58:00'),(14,'stress_user_11','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户11',1,'2026-12-08 17:58:00'),(15,'stress_user_12','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户12',1,'2026-12-08 17:58:00'),(16,'stress_user_13','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户13',1,'2026-12-08 17:58:00'),(17,'stress_user_14','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户14',1,'2026-12-08 17:58:00'),(18,'stress_user_15','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户15',1,'2026-12-08 17:58:00'),(19,'stress_user_16','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户16',1,'2026-12-08 17:58:00'),(20,'stress_user_17','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户17',1,'2026-12-08 17:58:00'),(21,'stress_user_18','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户18',1,'2026-12-08 17:58:00'),(22,'stress_user_19','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户19',1,'2026-12-08 17:58:00'),(23,'stress_user_20','$2a$10$Z6AdCCyHLXK2chh6rFid5.bnyhtbh1ZMf9nk9HXkJzUDK0v4oJij2','压力测试用户20',1,'2026-12-08 17:58:00'),(35,'test_user_24','$2a$10$5c206D9rYqYhcXkRrnl.V.UdS36Bxq63uAwDh8sTAt5rvlHN7haCy','测试用户24',1,'2026-12-08 19:50:53'),(36,'test02','$2a$10$CrVif5z/7N.OmTu9Y0.qO.3ZXyx/C9Ggf/46jnNjk/7WxR7/jnSWe','test02',1,'2026-12-09 16:38:07');
/*!40000 ALTER TABLE `seckill_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'seckill'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-10 20:20:20
