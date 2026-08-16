-- =============================================================================
-- 积分帖：unlock_score 字段 + 解锁关系表（仅本地 / 测试环境）
-- =============================================================================
-- 警告：请勿对线上库执行本脚本
-- =============================================================================

USE smart_alumni_db;

-- 帖子定价字段（0=免费）；若列已存在会报错，可忽略后继续执行建表
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'smart_alumni_db'
    AND TABLE_NAME = 'tb_post'
    AND COLUMN_NAME = 'unlock_score'
);
SET @ddl := IF(@col_exists = 0,
  'ALTER TABLE `tb_post` ADD COLUMN `unlock_score` int NOT NULL DEFAULT 0 COMMENT ''积分帖解锁价格（0表示免费）'' AFTER `video_count`',
  'SELECT ''unlock_score already exists'' AS info');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `tb_post_unlock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '解锁人用户ID',
  `author_id` bigint NOT NULL COMMENT '帖子作者（收款人）用户ID',
  `amount` int NOT NULL COMMENT '支付积分（正数）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_user`(`post_id` ASC, `user_id` ASC) USING BTREE COMMENT '一帖一用户只能解锁一次',
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_author_id`(`author_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '帖子解锁记录表' ROW_FORMAT = DYNAMIC;
