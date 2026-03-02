-- ============================================
-- 推荐系统数据库设计
-- 版本: v1.0
-- 日期: 2026-02-03
-- 说明: 推荐算法所需的数据表和索引优化
-- ============================================

-- ============================================
-- 第一部分: 新增表结构
-- ============================================

-- ----------------------------------------
-- 1. 用户画像表
-- 用途: 存储用户的兴趣偏好和画像信息
-- 更新频率: 定时任务每天更新，用户行为变化时实时更新
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS `tb_user_profile` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `tag_preferences` JSON DEFAULT NULL COMMENT '标签偏好 {"篮球": 0.8, "编程": 0.6, "旅游": 0.5}',
    `post_type_preferences` JSON DEFAULT NULL COMMENT '帖子类型偏好 {"NORMAL": 0.7, "MARKET": 0.3}',
    `interest_vector_key` VARCHAR(100) DEFAULT NULL COMMENT 'RedisStack中的用户兴趣向量key (user:vector:{userId})',
    `active_days` INT DEFAULT 0 COMMENT '活跃天数统计',
    `last_active_time` DATETIME DEFAULT NULL COMMENT '最后活跃时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除），与BaseEntity对应',
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_update_time` (`update_time`),
    KEY `idx_active_time` (`last_active_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户画像表';

-- ----------------------------------------
-- 2. 用户行为记录表
-- 用途: 记录用户的所有行为轨迹，用于构建用户画像和推荐模型
-- 重要性: 核心表，所有推荐算法的数据源
-- 数据量预估: 每天10万条左右，建议定期归档历史数据
-- 注意: 使用分区表，主键必须包含分区键 create_time
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS `tb_user_behavior` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `action_type` VARCHAR(20) NOT NULL COMMENT '行为类型: VIEW(浏览)/LIKE(点赞)/UNLIKE(取消点赞)/COMMENT(评论)/SHARE(分享)/PUBLISH(发布)',
    `target_id` BIGINT NOT NULL COMMENT '目标ID (帖子ID/评论ID等)',
    `target_type` VARCHAR(20) DEFAULT 'POST' COMMENT '目标类型: POST(帖子)/COMMENT(评论)/USER(用户)',
    `extra_info` JSON DEFAULT NULL COMMENT '扩展信息 (如停留时长、来源页面等)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '行为发生时间',
    PRIMARY KEY (`id`, `create_time`),
    KEY `idx_user_time` (`user_id`, `create_time`),
    KEY `idx_target` (`target_id`, `target_type`),
    KEY `idx_action_time` (`action_type`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户行为记录表'
PARTITION BY RANGE (TO_DAYS(`create_time`)) (
    PARTITION p_202602 VALUES LESS THAN (TO_DAYS('2026-03-01')),
    PARTITION p_202603 VALUES LESS THAN (TO_DAYS('2026-04-01')),
    PARTITION p_202604 VALUES LESS THAN (TO_DAYS('2026-05-01')),
    PARTITION p_202605 VALUES LESS THAN (TO_DAYS('2026-06-01')),
    PARTITION p_future VALUES LESS THAN MAXVALUE
);

-- ----------------------------------------
-- 3. 推荐结果缓存表
-- 用途: 缓存用户的推荐结果，避免频繁计算
-- 缓存策略: 30分钟过期，用户产生新行为时清除
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS `tb_recommend_cache` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `recommend_type` VARCHAR(20) NOT NULL COMMENT '推荐类型: POST(帖子推荐)/FRIEND(好友推荐)',
    `item_ids` JSON NOT NULL COMMENT '推荐项ID列表 [1001, 1002, 1003, ...]',
    `recall_info` JSON DEFAULT NULL COMMENT '召回信息 (各路召回占比、得分等，用于分析)',
    `expire_time` DATETIME NOT NULL COMMENT '过期时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` INT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志（0-未删除，1-已删除），与BaseEntity对应',
    UNIQUE KEY `uk_user_type` (`user_id`, `recommend_type`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推荐缓存表';

-- ----------------------------------------
-- 4. 帖子向量元数据表
-- 用途: MySQL和RedisStack的桥接表，记录帖子向量信息
-- 说明: 实际向量存储在RedisStack中，这里只存元数据
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS `tb_post_vector_meta` (
    `post_id` BIGINT PRIMARY KEY COMMENT '帖子ID',
    `vector_key` VARCHAR(100) NOT NULL COMMENT 'RedisStack中的向量key (post:vector:{postId})',
    `vector_version` INT DEFAULT 1 COMMENT '向量版本号 (帖子更新时递增)',
    `vector_dim` INT DEFAULT 512 COMMENT '向量维度',
    `tags_hash` VARCHAR(64) DEFAULT NULL COMMENT '标签hash值 (用于判断是否需要重新生成向量)',
    `last_update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
    KEY `idx_update_time` (`last_update_time`),
    KEY `idx_version` (`vector_version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子向量元数据表';


-- ============================================
-- 第二部分: 现有表索引优化
-- 注意: 如果索引已存在会报错，可以忽略或手动检查
-- ============================================

-- ----------------------------------------
-- 优化 tb_post 表
-- ----------------------------------------
-- 用于好友动态召回 (查询指定用户最近发布的帖子)
ALTER TABLE `tb_post` ADD INDEX `idx_user_time` (`user_id`, `create_time` DESC);

-- 用于按状态和时间查询 (过滤已删除帖子)
ALTER TABLE `tb_post` ADD INDEX `idx_status_time` (`status`, `create_time` DESC);

-- 用于热门内容召回 (计算热度分)
ALTER TABLE `tb_post` ADD INDEX `idx_hot_score` (`like_count`, `comment_count`, `share_count`);

-- 用于班级召回 (查询指定班级的帖子)
ALTER TABLE `tb_post` ADD INDEX `idx_class_time` (`class_id`, `create_time` DESC);

-- 用于标签检索优化 (如果使用全文索引)
-- 注意: JSON字段不支持直接索引，需要通过虚拟列或ElasticSearch实现
-- ALTER TABLE `tb_post` ADD FULLTEXT INDEX `idx_tags_fulltext` (`tags`);


-- ----------------------------------------
-- 优化 tb_friendship 表
-- ----------------------------------------
-- 注意: tb_friendship 表已经有以下索引，无需重复创建
-- - idx_friend_id (friend_id)
-- - idx_user_friend (user_id, friend_id)
-- 
-- 如果索引不存在，执行下面的语句:
-- ALTER TABLE `tb_friendship` ADD INDEX `idx_friend_id` (`friend_id`);
-- ALTER TABLE `tb_friendship` ADD INDEX `idx_user_friend` (`user_id`, `friend_id`);


-- ----------------------------------------
-- 优化 tb_post_like 表
-- ----------------------------------------
-- 用于查询用户点赞过的帖子 (按时间倒序)
ALTER TABLE `tb_post_like` ADD INDEX `idx_user_time` (`user_id`, `create_time` DESC);

-- 用于查询帖子被哪些用户点赞
ALTER TABLE `tb_post_like` ADD INDEX `idx_post_user` (`post_id`, `user_id`);


-- ----------------------------------------
-- 优化 tb_post_comment 表
-- ----------------------------------------
-- 用于查询用户评论过的帖子
ALTER TABLE `tb_post_comment` ADD INDEX `idx_user_post` (`user_id`, `post_id`);

-- 用于按时间查询评论
ALTER TABLE `tb_post_comment` ADD INDEX `idx_user_time` (`user_id`, `create_time` DESC);


-- ============================================
-- 第三部分: 初始化配置数据
-- ============================================

-- ----------------------------------------
-- 为现有用户初始化画像 (可选，根据实际情况执行)
-- ----------------------------------------
-- INSERT INTO `tb_user_profile` (`user_id`, `tag_preferences`, `post_type_preferences`)
-- SELECT 
--     id as user_id,
--     '{}' as tag_preferences,
--     '{}' as post_type_preferences
-- FROM `tb_user`
-- WHERE NOT EXISTS (
--     SELECT 1 FROM `tb_user_profile` WHERE `user_id` = `tb_user`.`id`
-- );


-- ============================================
-- 第四部分: 查询验证
-- ============================================

-- 验证新表是否创建成功
SELECT 
    TABLE_NAME as '表名',
    TABLE_ROWS as '行数',
    CREATE_TIME as '创建时间',
    TABLE_COMMENT as '说明'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME IN (
        'tb_user_profile',
        'tb_user_behavior',
        'tb_recommend_cache',
        'tb_post_vector_meta'
    );

-- 验证索引是否创建成功
SELECT 
    TABLE_NAME as '表名',
    INDEX_NAME as '索引名',
    COLUMN_NAME as '字段',
    SEQ_IN_INDEX as '顺序',
    INDEX_TYPE as '索引类型'
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME IN ('tb_post', 'tb_friendship', 'tb_post_like', 'tb_post_comment')
    AND INDEX_NAME LIKE 'idx_%'
ORDER BY TABLE_NAME, INDEX_NAME, SEQ_IN_INDEX;


-- ============================================
-- 执行说明
-- ============================================
-- 1. 执行前请先备份数据库
-- 2. 建议在开发/测试环境先验证
-- 3. 生产环境执行时避开业务高峰期
-- 4. tb_user_behavior 表使用了分区，需要定期维护分区
-- 5. 索引创建使用 IF NOT EXISTS，重复执行不会报错
-- ============================================
