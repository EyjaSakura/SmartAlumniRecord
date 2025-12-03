-- ====================================================
-- 腾讯地图人脉功能 - 数据库表结构
-- ====================================================

-- 用户位置表
CREATE TABLE `user_location` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `longitude` DECIMAL(10, 7) NOT NULL COMMENT '经度（GCJ02坐标系 - 腾讯地图使用）',
  `latitude` DECIMAL(10, 7) NOT NULL COMMENT '纬度（GCJ02坐标系）',
  `fuzzy_longitude` DECIMAL(10, 7) COMMENT '模糊经度（对外显示）',
  `fuzzy_latitude` DECIMAL(10, 7) COMMENT '模糊纬度（对外显示）',
  `province` VARCHAR(50) COMMENT '省份',
  `city` VARCHAR(50) COMMENT '城市',
  `district` VARCHAR(50) COMMENT '区县',
  `address` VARCHAR(255) COMMENT '详细地址',
  `location_type` TINYINT DEFAULT 1 COMMENT '定位类型：1-GPS 2-基站 3-WiFi 4-手动',
  `accuracy` INT COMMENT '定位精度（米）',
  `is_visible` TINYINT DEFAULT 1 COMMENT '是否对外可见：0-隐藏 1-显示',
  `visibility_level` TINYINT DEFAULT 2 COMMENT '可见级别：1-精确(10米) 2-模糊到区(1公里) 3-模糊到市(5公里)',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` TINYINT DEFAULT 0 COMMENT '是否删除：0-未删除 1-已删除',
  UNIQUE INDEX `uk_user_id` (`user_id`),
  INDEX `idx_location` (`longitude`, `latitude`),
  INDEX `idx_city` (`city`),
  INDEX `idx_district` (`district`),
  INDEX `idx_is_visible` (`is_visible`),
  INDEX `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户位置表';

-- ====================================================
-- 说明：
-- 1. 腾讯地图使用 GCJ02 坐标系（火星坐标）
-- 2. longitude/latitude 存储真实位置
-- 3. fuzzy_longitude/fuzzy_latitude 存储模糊位置，对外显示
-- 4. user_id 建立唯一索引，一个用户只有一条位置记录
-- 5. 经纬度建立联合索引，用于范围查询优化
-- ====================================================

