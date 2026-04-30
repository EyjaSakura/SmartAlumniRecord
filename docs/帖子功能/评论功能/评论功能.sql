-- 评论功能数据库建表语句
-- 数据库：alumni
-- 创建时间：2026-01-05

-- ----------------------------
-- 表 1: 帖子评论表
-- 描述：存储帖子的评论数据，采用二级评论结构（顶级评论 + 次级回复）
-- ----------------------------
DROP TABLE IF EXISTS `tb_post_comment`;
CREATE TABLE `tb_post_comment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `post_id` bigint(20) NOT NULL COMMENT '帖子 ID',
  `user_id` bigint(20) NOT NULL COMMENT '评论用户 ID',
  `root_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '一级评论 ID（锚点），0 表示顶级评论',
  `parent_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '父评论 ID，0 表示顶级评论',
  `reply_to_user_id` bigint(20) DEFAULT NULL COMMENT '回复目标用户 ID（二级回复时使用）',
  `content` varchar(1000) NOT NULL COMMENT '评论内容',
  `images` json DEFAULT NULL COMMENT '评论图片 URL 列表（JSON 数组格式，最多 3 张）',
  `like_count` int(11) NOT NULL DEFAULT '0' COMMENT '点赞数',
  `reply_count` int(11) NOT NULL DEFAULT '0' COMMENT '子评论数',
  `hot_score` double NOT NULL DEFAULT '0' COMMENT '热度分（用于排序和置顶）',
  `path` varchar(100) NOT NULL COMMENT '评论层级路径（如：00001.00002.00003）',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '状态（0-已删除，1-正常，2-已屏蔽）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`) COMMENT '帖子 ID 索引 - 用于查询帖子评论',
  KEY `idx_root_id` (`root_id`) COMMENT '根评论 ID 索引 - 用于查询回复',
  KEY `idx_parent_id` (`parent_id`) COMMENT '父评论 ID 索引 - 用于查询子评论',
  KEY `idx_user_id` (`user_id`) COMMENT '用户 ID 索引 - 用于查询用户评论',
  KEY `idx_path` (`path`) COMMENT '路径索引 - 用于层级查询',
  KEY `idx_hot_score` (`hot_score`) COMMENT '热度分索引 - 用于排序',
  KEY `idx_status` (`status`) COMMENT '状态索引 - 用于过滤',
  KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引 - 用于时间排序'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='帖子评论表';

-- ----------------------------
-- 表 2: 评论点赞表
-- 描述：存储用户对评论的点赞关系
-- ----------------------------
DROP TABLE IF EXISTS `tb_post_comment_like`;
CREATE TABLE `tb_post_comment_like` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `comment_id` bigint(20) NOT NULL COMMENT '评论 ID',
  `user_id` bigint(20) NOT NULL COMMENT '点赞用户 ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`) COMMENT '联合唯一索引 - 防止重复点赞',
  KEY `idx_user_id` (`user_id`) COMMENT '用户 ID 索引 - 用于查询用户点赞',
  KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评论点赞表';

-- ----------------------------
-- 初始化数据（可选）
-- ----------------------------

-- 示例：插入一条顶级评论
INSERT INTO `tb_post_comment` (`post_id`, `user_id`, `root_id`, `parent_id`, `content`, `images`, `like_count`, `reply_count`, `hot_score`, `path`, `status`) 
VALUES (1, 100, 0, 0, '这是一条测试评论', NULL, 0, 0, 0.5, '00001', 1);

-- 示例：插入一条回复评论
INSERT INTO `tb_post_comment` (`post_id`, `user_id`, `root_id`, `parent_id`, `reply_to_user_id`, `content`, `images`, `like_count`, `reply_count`, `hot_score`, `path`, `status`) 
VALUES (1, 101, 1, 1, 100, '这是回复测试', NULL, 0, 0, 0.3, '00001.00001', 1);

-- 示例：插入一条点赞记录
INSERT INTO `tb_post_comment_like` (`comment_id`, `user_id`) 
VALUES (1, 102);

-- ----------------------------
-- 常用查询 SQL 示例
-- ----------------------------

-- 1. 分页查询帖子的顶级评论（按热度分降序）
SELECT * FROM tb_post_comment 
WHERE post_id = ? AND root_id = 0 AND status = 1 
ORDER BY hot_score DESC, create_time DESC 
LIMIT ?, ?;

-- 2. 分页查询某条评论的回复（按创建时间正序）
SELECT * FROM tb_post_comment 
WHERE post_id = ? AND root_id = ? AND status = 1 
ORDER BY create_time ASC 
LIMIT ?, ?;

-- 3. 查询用户是否点赞过某评论
SELECT COUNT(*) FROM tb_post_comment_like 
WHERE comment_id = ? AND user_id = ?;

-- 4. 查询用户点赞的所有评论 ID
SELECT comment_id FROM tb_post_comment_like 
WHERE user_id = ?;

-- 5. 查询帖子的置顶评论
SELECT * FROM tb_post_comment 
WHERE post_id = ? AND root_id = 0 AND hot_score = 1.7976931348623157E308 
LIMIT 1;

-- 6. 统计某评论的子评论数量
SELECT COUNT(*) FROM tb_post_comment 
WHERE parent_id = ? AND status = 1;

-- 7. 查询某父评论的最新 N 条子评论
SELECT * FROM tb_post_comment 
WHERE parent_id = ? AND status = 1 
ORDER BY create_time ASC 
LIMIT ?;

-- 8. 批量查询多个父评论的子评论（每个最多 N 条）
SELECT * FROM (
    SELECT *, 
           ROW_NUMBER() OVER (PARTITION BY parent_id ORDER BY create_time ASC) as rn
    FROM tb_post_comment 
    WHERE parent_id IN (?, ?, ?) AND status = 1
) t WHERE rn <= ?;

-- ----------------------------
-- 数据维护 SQL
-- ----------------------------

-- 软删除某条评论
UPDATE tb_post_comment SET status = 0 WHERE id = ?;

-- 屏蔽某条评论（内容违规）
UPDATE tb_post_comment SET status = 2 WHERE id = ?;

-- 批量删除某条评论的所有子评论
UPDATE tb_post_comment SET status = 0 WHERE parent_id = ?;

-- 重置评论点赞数（用于数据校正）
UPDATE tb_post_comment 
SET like_count = (
    SELECT COUNT(*) FROM tb_post_comment_like 
    WHERE comment_id = tb_post_comment.id
) WHERE id = ?;

-- 统计用户评论总数
SELECT COUNT(*) FROM tb_post_comment 
WHERE user_id = ? AND status = 1;

-- 统计帖子评论总数
SELECT COUNT(*) FROM tb_post_comment 
WHERE post_id = ? AND status = 1;

-- ----------------------------
-- 性能优化建议
-- ----------------------------
-- 1. 定期清理已删除评论（status=0）超过 30 天的数据
-- 2. 对 hot_score 进行定期更新，确保排序准确性
-- 3. 监控大表的索引使用情况，避免索引失效
-- 4. 考虑对历史评论数据进行分表或归档
