-- ================================================
-- 多模板发帖功能 - 模板配置表初始化脚本
-- ================================================

-- ================================================
-- 1. 创建表结构
-- ================================================

-- 1.1 模板配置表
CREATE TABLE IF NOT EXISTS `tb_post_template_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `template_code` VARCHAR(50) NOT NULL COMMENT '模板编码（NORMAL、MARKET、PARTNER、LOST_FOUND）',
    `template_name` VARCHAR(50) NOT NULL COMMENT '模板名称',
    `template_icon` VARCHAR(200) DEFAULT NULL COMMENT '模板图标URL',
    `template_desc` VARCHAR(200) DEFAULT NULL COMMENT '模板描述',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序号（数字越小越靠前）',
    `is_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用（0-禁用，1-启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子模板配置表';

-- 1.2 模板字段表
CREATE TABLE IF NOT EXISTS `tb_post_template_field` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `template_code` VARCHAR(50) NOT NULL COMMENT '模板编码',
    `field_code` VARCHAR(50) NOT NULL COMMENT '字段编码（对应extraData中的key）',
    `field_name` VARCHAR(50) NOT NULL COMMENT '字段名称（显示给用户）',
    `field_type` VARCHAR(20) NOT NULL COMMENT '字段类型（TEXT、TEXTAREA、NUMBER、SELECT、RADIO、DATE、DATETIME）',
    `is_required` TINYINT(1) DEFAULT 0 COMMENT '是否必填（0-否，1-是）',
    `default_value` VARCHAR(200) DEFAULT NULL COMMENT '默认值',
    `placeholder` VARCHAR(100) DEFAULT NULL COMMENT '占位提示文本',
    `validation_rule` VARCHAR(500) DEFAULT NULL COMMENT '验证规则（JSON格式）',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序号',
    `is_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用（0-禁用，1-启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_template_field` (`template_code`, `field_code`),
    KEY `idx_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子模板字段表';

-- 1.3 字段选项表
CREATE TABLE IF NOT EXISTS `tb_post_template_field_option` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `option_group` VARCHAR(50) NOT NULL COMMENT '选项分组（对应validation_rule中的ref值）',
    `option_value` VARCHAR(50) NOT NULL COMMENT '选项值（存储到数据库的值）',
    `option_label` VARCHAR(50) NOT NULL COMMENT '选项标签（显示给用户的文本）',
    `option_icon` VARCHAR(200) DEFAULT NULL COMMENT '选项图标URL',
    `sort_order` INT(11) DEFAULT 0 COMMENT '排序号',
    `is_enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用（0-禁用，1-启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_option_group` (`option_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子模板字段选项表';

-- ================================================
-- 2. 初始化模板配置数据
-- ================================================

INSERT INTO `tb_post_template_config` 
    (`template_code`, `template_name`, `template_icon`, `template_desc`, `sort_order`, `is_enabled`) 
VALUES
    ('NORMAL', '普通动态', '🏃', '分享日常生活、心情记录', 1, 1),
    ('MARKET', '闲置集市', '🏪', '二手交易、物品转让', 2, 1),
    ('PARTNER', '找搭子', '😊', '拼车、拼单、活动组队', 3, 1),
    ('LOST_FOUND', '失物招领', '❓', '失物招领、寻物启事', 4, 1);

-- ================================================
-- 3. 初始化模板字段数据
-- ================================================

-- 3.1 闲置集市字段
INSERT INTO `tb_post_template_field` 
    (`template_code`, `field_code`, `field_name`, `field_type`, `is_required`, `placeholder`, `validation_rule`, `sort_order`) 
VALUES
    ('MARKET', 'marketType', '交易类型', 'RADIO', 1, '请选择交易类型', '{"options": "ref:marketType"}', 1),
    ('MARKET', 'price', '价格', 'NUMBER', 0, '请输入价格（元）', '{"min": 0, "max": 999999, "precision": 2}', 2),
    ('MARKET', 'originalPrice', '原价', 'NUMBER', 0, '请输入原价（元）', '{"min": 0, "max": 999999, "precision": 2}', 3),
    ('MARKET', 'contactMethod', '联系方式', 'SELECT', 1, '请选择联系方式', '{"options": "ref:contactMethod"}', 4),
    ('MARKET', 'contactValue', '联系方式值', 'TEXT', 1, '请输入微信号/QQ号/手机号', '{"maxLength": 50}', 5),
    ('MARKET', 'category', '商品分类', 'SELECT', 1, '请选择商品分类', '{"options": "ref:marketCategory"}', 6),
    ('MARKET', 'condition', '成色描述', 'SELECT', 0, '请选择成色', '{"options": "ref:itemCondition"}', 7),
    ('MARKET', 'campus', '所属校区', 'SELECT', 0, '请选择校区', '{"options": "ref:campus"}', 8),
    ('MARKET', 'tradingMethod', '交易方式', 'SELECT', 0, '请选择交易方式', '{"options": "ref:tradingMethod"}', 9),
    ('MARKET', 'isNegotiable', '是否可议价', 'RADIO', 0, NULL, '{"options": "ref:yesNo"}', 10);

-- 3.2 找搭子字段
INSERT INTO `tb_post_template_field` 
    (`template_code`, `field_code`, `field_name`, `field_type`, `is_required`, `placeholder`, `validation_rule`, `sort_order`) 
VALUES
    ('PARTNER', 'partnerType', '活动类型', 'SELECT', 1, '请选择活动类型', '{"options": "ref:partnerType"}', 1),
    ('PARTNER', 'activityTime', '活动时间', 'DATETIME', 1, '请选择活动时间', NULL, 2),
    ('PARTNER', 'activityEndTime', '结束时间', 'DATETIME', 0, '请选择结束时间', NULL, 3),
    ('PARTNER', 'activityLocation', '活动地点', 'TEXT', 1, '请输入活动地点', '{"maxLength": 100}', 4),
    ('PARTNER', 'peopleNeeded', '需要人数', 'NUMBER', 1, '请输入需要人数', '{"min": 1, "max": 100}', 5),
    ('PARTNER', 'currentPeople', '当前人数', 'NUMBER', 0, '请输入当前人数', '{"min": 1, "max": 100, "default": 1}', 6),
    ('PARTNER', 'genderRequirement', '性别要求', 'RADIO', 0, NULL, '{"options": "ref:gender"}', 7),
    ('PARTNER', 'contactMethod', '联系方式', 'SELECT', 1, '请选择联系方式', '{"options": "ref:contactMethod"}', 8),
    ('PARTNER', 'contactValue', '联系方式值', 'TEXT', 1, '请输入联系方式', '{"maxLength": 50}', 9),
    ('PARTNER', 'description', '活动说明', 'TEXTAREA', 0, '请输入活动说明', '{"maxLength": 500}', 10),
    ('PARTNER', 'campus', '所属校区', 'SELECT', 0, '请选择校区', '{"options": "ref:campus"}', 11);

-- 3.3 失物招领字段
INSERT INTO `tb_post_template_field` 
    (`template_code`, `field_code`, `field_name`, `field_type`, `is_required`, `placeholder`, `validation_rule`, `sort_order`) 
VALUES
    ('LOST_FOUND', 'lostFoundType', '类型', 'RADIO', 1, NULL, '{"options": "ref:lostFoundType"}', 1),
    ('LOST_FOUND', 'itemCategory', '物品类别', 'SELECT', 1, '请选择物品类别', '{"options": "ref:itemCategory"}', 2),
    ('LOST_FOUND', 'itemName', '物品名称', 'TEXT', 1, '请输入物品名称', '{"maxLength": 50}', 3),
    ('LOST_FOUND', 'lostLocation', '地点', 'TEXT', 1, '请输入丢失/拾取地点', '{"maxLength": 100}', 4),
    ('LOST_FOUND', 'lostTime', '时间', 'DATETIME', 1, '请选择丢失/拾取时间', NULL, 5),
    ('LOST_FOUND', 'campus', '所属校区', 'SELECT', 0, '请选择校区', '{"options": "ref:campus"}', 6),
    ('LOST_FOUND', 'contactMethod', '联系方式', 'SELECT', 1, '请选择联系方式', '{"options": "ref:contactMethod"}', 7),
    ('LOST_FOUND', 'contactValue', '联系方式值', 'TEXT', 1, '请输入联系方式', '{"maxLength": 50}', 8),
    ('LOST_FOUND', 'features', '物品特征', 'TEXTAREA', 0, '请描述物品特征', '{"maxLength": 200}', 9),
    ('LOST_FOUND', 'reward', '酬谢说明', 'TEXT', 0, '请输入酬谢说明（可选）', '{"maxLength": 100}', 10);

-- ================================================
-- 4. 初始化字段选项数据
-- ================================================

-- 4.1 交易类型选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('marketType', 'SELL', '出售', 1),
    ('marketType', 'BUY', '求购', 2),
    ('marketType', 'FREE', '免费赠送', 3);

-- 4.2 联系方式选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('contactMethod', 'WECHAT', '微信', 1),
    ('contactMethod', 'QQ', 'QQ', 2),
    ('contactMethod', 'PHONE', '手机', 3);

-- 4.3 商品分类选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('marketCategory', 'TEXTBOOK', '教材资料', 1),
    ('marketCategory', 'ELECTRONICS', '电子数码', 2),
    ('marketCategory', 'SPORTS', '体育用品', 3),
    ('marketCategory', 'BEAUTY', '美妆护肤', 4),
    ('marketCategory', 'STUDY', '学习用品', 5),
    ('marketCategory', 'SHOES', '鞋服托包', 6),
    ('marketCategory', 'FOOD', '食品饮料', 7),
    ('marketCategory', 'FAST_DELIVERY', '快递', 8),
    ('marketCategory', 'OTHER', '其他', 9);

-- 4.4 成色描述选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('itemCondition', 'NEW', '全新', 1),
    ('itemCondition', 'LIKE_NEW', '九成新', 2),
    ('itemCondition', 'GOOD', '八成新', 3),
    ('itemCondition', 'FAIR', '七成新', 4);

-- 4.5 校区选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('campus', 'YUEHAI', '粤海校区', 1),
    ('campus', 'LIHU', '丽湖校区', 2);

-- 4.6 交易方式选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('tradingMethod', 'MEET', '面交', 1),
    ('tradingMethod', 'MAIL', '邮寄', 2),
    ('tradingMethod', 'PICKUP', '自提', 3);

-- 4.7 是否选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('yesNo', 'true', '是', 1),
    ('yesNo', 'false', '否', 2);

-- 4.8 找搭子活动类型选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('partnerType', 'CARPOOL', '拼车', 1),
    ('partnerType', 'GROUP_BUY', '拼单', 2),
    ('partnerType', 'LEISURE', '休闲', 3),
    ('partnerType', 'STUDY', '学习', 4),
    ('partnerType', 'SPORTS', '运动', 5),
    ('partnerType', 'MEAL', '干饭', 6),
    ('partnerType', 'TRAVEL', '旅行', 7),
    ('partnerType', 'OTHER', '其他', 8);

-- 4.9 性别要求选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('gender', 'UNLIMITED', '不限', 1),
    ('gender', 'MALE', '男', 2),
    ('gender', 'FEMALE', '女', 3);

-- 4.10 失物招领类型选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('lostFoundType', 'LOST', '失物招领（我捡到了）', 1),
    ('lostFoundType', 'FOUND', '寻物启事（我丢失了）', 2);

-- 4.11 物品类别选项
INSERT INTO `tb_post_template_field_option` 
    (`option_group`, `option_value`, `option_label`, `sort_order`) 
VALUES
    ('itemCategory', 'CARD', '校卡', 1),
    ('itemCategory', 'ID_CARD', '身份证', 2),
    ('itemCategory', 'ELECTRONICS', '数码产品', 3),
    ('itemCategory', 'DAILY', '生活用品', 4),
    ('itemCategory', 'STUDY', '学习用品', 5),
    ('itemCategory', 'OTHER', '其他', 6);

-- ================================================
-- 5. 数据验证查询
-- ================================================

-- 验证模板配置
SELECT * FROM tb_post_template_config ORDER BY sort_order;

-- 验证模板字段（闲置集市）
SELECT * FROM tb_post_template_field 
WHERE template_code = 'MARKET' 
ORDER BY sort_order;

-- 验证字段选项（商品分类）
SELECT * FROM tb_post_template_field_option 
WHERE option_group = 'marketCategory' 
ORDER BY sort_order;

-- ================================================
-- 6. 回滚脚本（如需删除）
-- ================================================

/*
DROP TABLE IF EXISTS tb_post_template_field_option;
DROP TABLE IF EXISTS tb_post_template_field;
DROP TABLE IF EXISTS tb_post_template_config;
*/
