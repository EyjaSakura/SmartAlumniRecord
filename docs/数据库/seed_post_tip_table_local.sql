-- =============================================================================
-- 帖子打赏关系表（仅本地 / 测试环境）
-- =============================================================================
-- 用途：支撑 P2-1「一帖一用户一次打赏」幂等约束
-- 警告：请勿对线上库执行本脚本
-- =============================================================================

USE smart_alumni_db;

CREATE TABLE IF NOT EXISTS `tb_post_tip` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '打赏人用户ID',
  `author_id` bigint NOT NULL COMMENT '帖子作者（收款人）用户ID',
  `amount` int NOT NULL COMMENT '打赏积分（正数）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_user`(`post_id` ASC, `user_id` ASC) USING BTREE COMMENT '一帖一用户只能打赏一次',
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_author_id`(`author_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '帖子打赏记录表' ROW_FORMAT = DYNAMIC;
