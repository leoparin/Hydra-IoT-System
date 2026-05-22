-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS `hydra_iot` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `hydra_iot`;

-- 2. 创建设备资产表 (对应你的第一张截图)
-- 作用：存储每个设备的最新状态，用于前端列表展示
CREATE TABLE IF NOT EXISTS `devices` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `device_id` varchar(64) NOT NULL COMMENT '设备ID',
  `device_name` varchar(128) DEFAULT NULL COMMENT '设备名称',
  `status` varchar(32) DEFAULT 'offline' COMMENT '在线状态',
  `latest_temperature` double DEFAULT NULL COMMENT '最新温度',
  `latest_humidity` double DEFAULT NULL COMMENT '最新湿度',
  `latest_updated_at` datetime DEFAULT NULL COMMENT '最新更新时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_id` (`device_id`) -- 确保每个device_id只有一条记录
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 创建遥测历史记录表 (对应你的第二张截图)
-- 作用：存储所有的历史轨迹，用于以后画折线图
CREATE TABLE IF NOT EXISTS `device_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `device_id` varchar(64) NOT NULL COMMENT '设备ID',
  `temperature` double DEFAULT NULL COMMENT '温度',
  `humidity` double DEFAULT NULL COMMENT '湿度',
  `timestamp` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上报时间',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`) -- 增加索引，提升按设备查询历史的速度
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 插入初始数据（可选，方便你部署完直接能看到东西）
INSERT IGNORE INTO `devices` (`device_id`, `device_name`, `status`) 
VALUES ('SENSOR-PYTHON-01', '模拟温湿度传感器01', 'offline');