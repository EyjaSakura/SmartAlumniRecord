-- 地区城市表
-- 基于2025年中国行政区划（省/市/区县/街道四级）
DROP TABLE IF EXISTS `tb_city`;

CREATE TABLE `tb_city` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `code` VARCHAR(20) NOT NULL COMMENT '地区代码（唯一标识），例如：150000000（省级）',
    `name` VARCHAR(100) NOT NULL COMMENT '地区名称',
    `post_code` VARCHAR(10) DEFAULT NULL COMMENT '邮政编码',
    `parent_code` VARCHAR(20) DEFAULT NULL COMMENT '父级地区代码，顶层节点（省级）为空',
    `level` TINYINT NOT NULL COMMENT '层级：1-省级, 2-市级, 3-区县级, 4-街道/乡镇级',
    `full_path` VARCHAR(500) DEFAULT NULL COMMENT '完整路径，例如：150000000/150100000/150102000/150102001',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标识：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_code` (`parent_code`),
    KEY `idx_level` (`level`),
    KEY `idx_name` (`name`),
    KEY `idx_full_path` (`full_path`(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='地区城市表';

