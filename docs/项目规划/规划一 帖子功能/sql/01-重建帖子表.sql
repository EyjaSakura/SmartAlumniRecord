/*
 * 帖子表结构重建脚本
 * 方案：Content Block（内容块）结构化存储
 * 
 * 说明：本脚本会删除旧的帖子表并创建新表
 * 使用前提：确认 tb_post 表中没有重要数据
 * 
 * 执行方式：
 * mysql -u root -p smart_alumni_db < 01-重建帖子表.sql
 * 
 * 创建时间：2025-11-27
 * 维护团队：SmartAlumniRecord
 */

-- ============================================
-- 第一步：删除旧表（谨慎操作！）
-- ============================================

-- 删除帖子相关表
DROP TABLE IF EXISTS `tb_post_comment`;
DROP TABLE IF EXISTS `tb_post_like`;
DROP TABLE IF EXISTS `tb_post`;

-- ============================================
-- 第二步：创建新的帖子表
-- ============================================

CREATE TABLE `tb_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '发帖用户ID',
  `class_id` bigint NULL DEFAULT NULL COMMENT '所属班级ID（可为空，为空表示个人动态）',
  
  -- ===== 新增字段：标题和内容块 =====
  `title` varchar(100) NULL COMMENT '帖子标题（可选，适用于通知公告）',
  `content` text NULL COMMENT '纯文本内容（从content_blocks提取，用于搜索和生成摘要）',
  `content_blocks` longtext NOT NULL COMMENT '内容块（JSON格式，存储结构化内容，包含文本/图片/视频）',
  
  -- ===== 地理位置信息 =====
  `location` varchar(255) NULL COMMENT '发帖地点',
  `longitude` decimal(10, 7) NULL COMMENT '经度',
  `latitude` decimal(10, 7) NULL COMMENT '纬度',
  
  -- ===== 帖子属性 =====
  `post_type` tinyint NOT NULL DEFAULT 1 COMMENT '帖子类型（1-普通动态，2-班级动态，3-通知公告）',
  `is_top` tinyint NOT NULL DEFAULT 0 COMMENT '是否置顶（0-否，1-是）',
  `top_time` datetime NULL DEFAULT NULL COMMENT '置顶时间',
  
  -- ===== 统计字段 =====
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞数',
  `comment_count` int NOT NULL DEFAULT 0 COMMENT '评论数',
  `share_count` int NOT NULL DEFAULT 0 COMMENT '分享数',
  `image_count` int NOT NULL DEFAULT 0 COMMENT '图片数量（冗余字段，便于统计和筛选）',
  `video_count` int NOT NULL DEFAULT 0 COMMENT '视频数量（冗余字段，便于统计和筛选）',
  
  -- ===== 状态管理 =====
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-已删除，1-正常，2-已屏蔽）',
  
  -- ===== 时间戳 =====
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  -- ===== 主键 =====
  PRIMARY KEY (`id`) USING BTREE,
  
  -- ===== 普通索引 =====
  INDEX `idx_user_id` (`user_id`) USING BTREE COMMENT '用户ID索引',
  INDEX `idx_class_id` (`class_id`) USING BTREE COMMENT '班级ID索引',
  INDEX `idx_post_type` (`post_type`) USING BTREE COMMENT '帖子类型索引',
  INDEX `idx_create_time` (`create_time`) USING BTREE COMMENT '创建时间索引',
  INDEX `idx_status` (`status`) USING BTREE COMMENT '状态索引',
  
  -- ===== 复合索引（优化查询性能） =====
  INDEX `idx_class_create` (`class_id`, `create_time` DESC) USING BTREE COMMENT '班级+时间复合索引',
  INDEX `idx_user_create` (`user_id`, `create_time` DESC) USING BTREE COMMENT '用户+时间复合索引',
  INDEX `idx_status_top_create` (`status`, `is_top` DESC, `create_time` DESC) USING BTREE COMMENT '状态+置顶+时间复合索引',
  
  -- ===== 全文搜索索引 =====
  FULLTEXT INDEX `ft_content` (`title`, `content`) WITH PARSER ngram COMMENT '全文搜索索引（标题+内容）'
  
) ENGINE=InnoDB 
  AUTO_INCREMENT=1 
  DEFAULT CHARSET=utf8mb4 
  COLLATE=utf8mb4_unicode_ci 
  COMMENT='帖子表（采用ContentBlock结构化存储）' 
  ROW_FORMAT=Dynamic;

-- ============================================
-- 第三步：重建帖子点赞表
-- ============================================

CREATE TABLE `tb_post_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '点赞用户ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`) USING BTREE,
  
  -- ===== 唯一索引（防止重复点赞） =====
  UNIQUE INDEX `uk_post_user` (`post_id`, `user_id`) USING BTREE COMMENT '帖子+用户唯一索引',
  
  -- ===== 普通索引 =====
  INDEX `idx_post_id` (`post_id`) USING BTREE COMMENT '帖子ID索引',
  INDEX `idx_user_id` (`user_id`) USING BTREE COMMENT '用户ID索引',
  INDEX `idx_create_time` (`create_time`) USING BTREE COMMENT '创建时间索引'
  
) ENGINE=InnoDB 
  AUTO_INCREMENT=1 
  DEFAULT CHARSET=utf8mb4 
  COLLATE=utf8mb4_unicode_ci 
  COMMENT='帖子点赞表' 
  ROW_FORMAT=Dynamic;

-- ============================================
-- 第四步：重建帖子评论表
-- ============================================

CREATE TABLE `tb_post_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '评论用户ID',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父评论ID（0表示顶级评论）',
  `reply_to_user_id` bigint NULL DEFAULT NULL COMMENT '回复目标用户ID（二级回复时使用）',
  `content` text NOT NULL COMMENT '评论内容',
  `images` text NULL COMMENT '评论图片URL列表（JSON数组格式，最多3张）',
  `like_count` int NOT NULL DEFAULT 0 COMMENT '点赞数',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（0-已删除，1-正常，2-已屏蔽）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`) USING BTREE,
  
  -- ===== 普通索引 =====
  INDEX `idx_post_id` (`post_id`) USING BTREE COMMENT '帖子ID索引',
  INDEX `idx_user_id` (`user_id`) USING BTREE COMMENT '用户ID索引',
  INDEX `idx_parent_id` (`parent_id`) USING BTREE COMMENT '父评论ID索引',
  INDEX `idx_create_time` (`create_time`) USING BTREE COMMENT '创建时间索引',
  
  -- ===== 复合索引 =====
  INDEX `idx_post_create` (`post_id`, `create_time` DESC) USING BTREE COMMENT '帖子+时间复合索引'
  
) ENGINE=InnoDB 
  AUTO_INCREMENT=1 
  DEFAULT CHARSET=utf8mb4 
  COLLATE=utf8mb4_unicode_ci 
  COMMENT='帖子评论表' 
  ROW_FORMAT=Dynamic;

-- ============================================
-- 第五步：插入测试数据（可选）
-- ============================================

-- 插入测试帖子1：纯文本帖子
INSERT INTO `tb_post` (
  `user_id`, 
  `title`, 
  `content`, 
  `content_blocks`, 
  `post_type`,
  `image_count`,
  `video_count`
) VALUES (
  1,
  '今天学习Spring Boot',
  '今天学习了Spring Boot的自动配置原理，收获很大！',
  '[{"type":"text","order":1,"content":"今天学习了Spring Boot的自动配置原理，收获很大！"}]',
  1,
  0,
  0
);

-- 插入测试帖子2：图文混排帖子
INSERT INTO `tb_post` (
  `user_id`,
  `class_id`,
  `title`,
  `content`,
  `content_blocks`,
  `location`,
  `longitude`,
  `latitude`,
  `post_type`,
  `image_count`,
  `video_count`
) VALUES (
  1,
  1,
  '深圳大学图书馆打卡',
  '今天去深圳大学图书馆打卡，环境真的很棒！图书馆的自习区特别安静，适合专注学习。',
  '[
    {
      "type":"text",
      "order":1,
      "content":"今天去深圳大学图书馆打卡，环境真的很棒！"
    },
    {
      "type":"image",
      "order":2,
      "url":"https://cdn.example.com/posts/images/library1.jpg",
      "thumbnail":"https://cdn.example.com/posts/images/library1_thumb.jpg",
      "width":1080,
      "height":1920,
      "fileSize":2048576
    },
    {
      "type":"text",
      "order":3,
      "content":"图书馆的自习区特别安静，适合专注学习。"
    },
    {
      "type":"image",
      "order":4,
      "url":"https://cdn.example.com/posts/images/library2.jpg",
      "thumbnail":"https://cdn.example.com/posts/images/library2_thumb.jpg",
      "width":1080,
      "height":810,
      "fileSize":1536000
    }
  ]',
  '深圳大学图书馆',
  113.936644,
  22.534892,
  1,
  2,
  0
);

-- 插入测试帖子3：包含视频的帖子
INSERT INTO `tb_post` (
  `user_id`,
  `class_id`,
  `title`,
  `content`,
  `content_blocks`,
  `post_type`,
  `image_count`,
  `video_count`
) VALUES (
  1,
  1,
  '2025年校友年会精彩瞬间',
  '深圳大学2025年校友年会精彩瞬间！感谢所有到场的校友，期待明年再相聚！',
  '[
    {
      "type":"text",
      "order":1,
      "content":"深圳大学2025年校友年会精彩瞬间！"
    },
    {
      "type":"video",
      "order":2,
      "url":"https://cdn.example.com/posts/videos/event2025.mp4",
      "coverUrl":"https://cdn.example.com/posts/videos/event2025_cover.jpg",
      "width":1920,
      "height":1080,
      "duration":120,
      "fileSize":10485760
    },
    {
      "type":"text",
      "order":3,
      "content":"感谢所有到场的校友，期待明年再相聚！"
    }
  ]',
  2,
  0,
  1
);

-- ============================================
-- 第六步：验证表结构
-- ============================================

-- 查看表结构
SHOW CREATE TABLE `tb_post`;

-- 查看索引
SHOW INDEX FROM `tb_post`;

-- 查询测试数据
SELECT 
  id,
  title,
  SUBSTRING(content, 1, 50) as content_preview,
  image_count,
  video_count,
  create_time
FROM `tb_post`;

-- 验证JSON数据格式
SELECT 
  id,
  title,
  JSON_VALID(content_blocks) as is_valid_json,
  JSON_LENGTH(content_blocks) as block_count,
  content_blocks
FROM `tb_post`;

-- ============================================
-- 执行完成提示
-- ============================================

SELECT '✅ 帖子表重建完成！' as message;
SELECT '✅ 已创建3条测试数据' as message;
SELECT '✅ 请检查表结构和测试数据是否正确' as message;

