-- ================================================
-- 多模板发帖功能 - 数据库变更脚本
-- ================================================

-- 1. 为 tb_post 表添加模板相关字段
-- ================================================

-- 添加模板类型字段
ALTER TABLE tb_post 
ADD COLUMN template_type VARCHAR(20) DEFAULT 'NORMAL' 
COMMENT '模板类型：NORMAL-普通动态, MARKET-闲置集市, PARTNER-找搭子, LOST_FOUND-失物招领' 
AFTER post_type;

-- 添加扩展数据字段（JSON格式）
ALTER TABLE tb_post 
ADD COLUMN extra_data JSON 
COMMENT '模板扩展数据，存储不同模板的特有字段' 
AFTER template_type;

-- 为模板类型添加索引（提升按模板类型查询的性能）
ALTER TABLE tb_post 
ADD INDEX idx_template_type (template_type);

-- ================================================
-- 2. 数据迁移：为现有数据设置默认值
-- ================================================

-- 将现有帖子的模板类型设置为 NORMAL（普通动态）
UPDATE tb_post 
SET template_type = 'NORMAL' 
WHERE template_type IS NULL;

-- ================================================
-- 3. 查询示例：使用 JSON 函数查询扩展字段
-- ================================================

-- 示例1：查询闲置集市中价格在100-500之间的帖子
SELECT 
    id,
    title,
    template_type,
    extra_data->>'$.price' AS price,
    extra_data->>'$.category' AS category
FROM tb_post
WHERE template_type = 'MARKET'
  AND CAST(extra_data->>'$.price' AS DECIMAL(10,2)) BETWEEN 100 AND 500
  AND status = 'NORMAL';

-- 示例2：查询找搭子中需要学习的活动
SELECT 
    id,
    title,
    extra_data->>'$.partnerType' AS partner_type,
    extra_data->>'$.activityTime' AS activity_time,
    extra_data->>'$.activityLocation' AS location
FROM tb_post
WHERE template_type = 'PARTNER'
  AND extra_data->>'$.partnerType' = 'STUDY'
  AND status = 'NORMAL';

-- 示例3：查询失物招领中某个校区的帖子
SELECT 
    id,
    title,
    extra_data->>'$.lostFoundType' AS type,
    extra_data->>'$.campus' AS campus,
    extra_data->>'$.itemCategory' AS item_category
FROM tb_post
WHERE template_type = 'LOST_FOUND'
  AND extra_data->>'$.campus' = '粤海校区'
  AND status = 'NORMAL';

-- ================================================
-- 4. 完整表结构（参考）
-- ================================================

/*
CREATE TABLE `tb_post` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '发帖用户ID',
    `class_id` BIGINT(20) DEFAULT NULL COMMENT '所属班级ID',
    
    -- 内容信息
    `title` VARCHAR(100) DEFAULT NULL COMMENT '帖子标题',
    `cover` VARCHAR(500) DEFAULT NULL COMMENT '封面图片',
    `content` TEXT DEFAULT NULL COMMENT '纯文本内容',
    `content_blocks` JSON DEFAULT NULL COMMENT '内容块（JSON格式）',
    
    -- 地理位置
    `location` VARCHAR(100) DEFAULT NULL COMMENT '发帖地点',
    `longitude` DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
    `latitude` DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
    
    -- 标签
    `tags` JSON DEFAULT NULL COMMENT '标签列表',
    
    -- 帖子属性
    `post_type` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '帖子类型：NORMAL-普通动态, CLASS-班级动态, NOTICE-通知公告',
    `template_type` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '模板类型：NORMAL-普通动态, MARKET-闲置集市, PARTNER-找搭子, LOST_FOUND-失物招领',
    `extra_data` JSON DEFAULT NULL COMMENT '模板扩展数据',
    `is_top` TINYINT(1) DEFAULT 0 COMMENT '是否置顶：0-否, 1-是',
    `top_time` DATETIME DEFAULT NULL COMMENT '置顶时间',
    
    -- 统计字段
    `view_count` BIGINT(20) DEFAULT 0 COMMENT '浏览次数',
    `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
    `comment_count` INT(11) DEFAULT 0 COMMENT '评论数',
    `share_count` INT(11) DEFAULT 0 COMMENT '分享数',
    `image_count` INT(11) DEFAULT 0 COMMENT '图片数量',
    `video_count` INT(11) DEFAULT 0 COMMENT '视频数量',
    
    -- 状态管理
    `status` VARCHAR(20) DEFAULT 'REVIEWING' COMMENT '状态：DELETED-已删除, NORMAL-正常, BLOCKED-已屏蔽, REVIEWING-审核中',
    
    -- 通用字段
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人',
    `is_deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除：0-未删除, 1-已删除',
    
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_class_id` (`class_id`),
    KEY `idx_status` (`status`),
    KEY `idx_template_type` (`template_type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';
*/

-- ================================================
-- 5. 回滚脚本（如需撤销变更）
-- ================================================

/*
-- 删除索引
ALTER TABLE tb_post DROP INDEX idx_template_type;

-- 删除字段
ALTER TABLE tb_post DROP COLUMN extra_data;
ALTER TABLE tb_post DROP COLUMN template_type;
*/
