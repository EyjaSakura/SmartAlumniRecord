-- 行业分类表
-- 基于《国民经济行业分类》（GB/T 4754-2017）
CREATE TABLE IF NOT EXISTS `tb_industry` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `code` VARCHAR(10) NOT NULL COMMENT '行业代码（唯一标识），例如：A, 01, 011, 0111',
    `name` VARCHAR(200) NOT NULL COMMENT '行业名称',
    `parent_code` VARCHAR(10) DEFAULT NULL COMMENT '父级行业代码，顶层节点为空',
    `level` TINYINT(1) NOT NULL COMMENT '层级：1-大类(A-T), 2-中类(01-97), 3-小类(011-970), 4-细类(0111-9700)',
    `full_path` VARCHAR(500) DEFAULT NULL COMMENT '完整路径，例如：A/01/011/0111',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序号',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_code` (`parent_code`),
    KEY `idx_level` (`level`),
    KEY `idx_name` (`name`(50)),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行业分类表';

