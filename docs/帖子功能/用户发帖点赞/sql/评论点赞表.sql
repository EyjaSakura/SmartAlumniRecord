-- ============================================
-- 评论点赞表创建脚本
-- 功能：记录用户对评论的点赞关系
-- ============================================

CREATE TABLE `tb_post_comment_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `comment_id` bigint NOT NULL COMMENT '评论ID',
  `user_id` bigint NOT NULL COMMENT '点赞用户ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`) USING BTREE,
  
  -- ===== 唯一索引（防止重复点赞） =====
  UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`) USING BTREE COMMENT '评论+用户唯一索引',
  
  -- ===== 普通索引 =====
  KEY `idx_comment_id` (`comment_id`) USING BTREE COMMENT '评论ID索引',
  KEY `idx_user_id` (`user_id`) USING BTREE COMMENT '用户ID索引',
  KEY `idx_create_time` (`create_time`) USING BTREE COMMENT '创建时间索引'
  
) ENGINE=InnoDB 
  AUTO_INCREMENT=1 
  DEFAULT CHARSET=utf8mb4 
  COLLATE=utf8mb4_unicode_ci 
  COMMENT='评论点赞表' 
  ROW_FORMAT=Dynamic;

