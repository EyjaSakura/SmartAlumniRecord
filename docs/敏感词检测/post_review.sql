-- ============================================
-- 帖子审核表
-- ============================================
-- 说明：
-- 1. 记录帖子的每次审核操作
-- 2. 支持机器审核和人工审核
-- 3. 按时间顺序记录所有审核意见
-- ============================================

CREATE TABLE `tb_post_review` (
  -- ===== 主键（继承自 BaseEntity）=====
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  
  -- ===== 关联信息 =====
  `post_id` bigint NOT NULL COMMENT '帖子ID（关联 tb_post.id）',
  
  -- ===== 操作人信息 =====
  `operator_id` bigint NOT NULL DEFAULT '0' COMMENT '操作人ID（0表示系统自动审核）',
  `operator_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '系统' COMMENT '操作人姓名',
  
  -- ===== 审核意见 =====
  `opinion` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '审核意见',
  
  -- ===== 时间信息（继承自 BaseEntity）=====
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（操作时间）',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '删除标志（0-未删除，1-已删除）',
  
  -- ===== 索引 =====
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_post_id` (`post_id`) USING BTREE COMMENT '帖子ID索引',
  KEY `idx_operator_id` (`operator_id`) USING BTREE COMMENT '操作人ID索引',
  KEY `idx_create_time` (`create_time`) USING BTREE COMMENT '创建时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC 
COMMENT='帖子审核表（记录帖子的审核操作历史）';

-- ============================================
-- 示例数据
-- ============================================
-- 系统自动审核
INSERT INTO `tb_post_review` (`post_id`, `operator_id`, `operator_name`, `opinion`) 
VALUES (1, 0, '系统', '机器审核通过，内容正常');

-- 机器审核发现风险
INSERT INTO `tb_post_review` (`post_id`, `operator_id`, `operator_name`, `opinion`) 
VALUES (2, 0, '系统', '机器审核发现疑似违规内容：广告（置信度：85），命中关键词：["优惠券", "加微信"]');

-- 人工审核通过
INSERT INTO `tb_post_review` (`post_id`, `operator_id`, `operator_name`, `opinion`) 
VALUES (2, 1001, '张三', '人工复审通过，内容正常');

-- 人工审核拒绝
INSERT INTO `tb_post_review` (`post_id`, `operator_id`, `operator_name`, `opinion`) 
VALUES (3, 1002, '李四', '内容违规，包含违法信息，予以屏蔽');

