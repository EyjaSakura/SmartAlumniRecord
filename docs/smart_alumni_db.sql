-- =============================================
-- 智能校友录 - 完整数据库建表脚本
-- =============================================
-- 数据库版本: 1.0
-- 创建日期: 2025-11-08
-- 描述: 智能校友录系统完整数据库表结构及初始化数据
-- =============================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `smart_alumni_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `smart_alumni_db`;

-- =============================================
-- 1. 用户权限模块（5张表）
-- =============================================

-- 1.1 用户表
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名（唯一）',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（加密后）',
  `wx_mp_code` VARCHAR(100) DEFAULT NULL COMMENT '微信小程序OpenID',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `gender` TINYINT DEFAULT 0 COMMENT '性别（0-未知，1-男，2-女）',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  
  -- 新增校友录相关字段
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `student_id` VARCHAR(50) DEFAULT NULL COMMENT '学号/工号',
  `user_type` TINYINT DEFAULT 1 COMMENT '用户类型（1-学生，2-教师，3-校友）',
  `admission_year` INT DEFAULT NULL COMMENT '入学年份',
  `graduation_year` INT DEFAULT NULL COMMENT '毕业年份',
  `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
  
  -- 工作信息
  `company_name` VARCHAR(200) DEFAULT NULL COMMENT '当前工作单位',
  `job_title` VARCHAR(100) DEFAULT NULL COMMENT '职位',
  `industry` VARCHAR(100) DEFAULT NULL COMMENT '所在行业',
  
  -- 联系信息
  `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区/县',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
  `longitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '经度',
  `latitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '纬度',
  
  -- 个人信息
  `bio` VARCHAR(500) DEFAULT NULL COMMENT '个人简介/一句话介绍',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `qq` VARCHAR(20) DEFAULT NULL COMMENT 'QQ号',
  `wechat` VARCHAR(50) DEFAULT NULL COMMENT '微信号',
  
  -- 是否为档长
  `is_class_leader` TINYINT DEFAULT 0 COMMENT '是否为档长（0-否，1-是）',
  
  -- 基础字段
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_city` (`province`, `city`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 1.2 角色表
DROP TABLE IF EXISTS `tb_role`;
CREATE TABLE `tb_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码（唯一，如：ADMIN、USER、CLASS_LEADER）',
  `role_name` VARCHAR(100) NOT NULL COMMENT '角色名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 1.3 权限表
DROP TABLE IF EXISTS `tb_permission`;
CREATE TABLE `tb_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID（0表示顶级权限）',
  `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码（唯一，如：post:create、user:update）',
  `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
  `permission_type` TINYINT DEFAULT 1 COMMENT '权限类型（1-菜单，2-按钮，3-接口）',
  `url` VARCHAR(255) DEFAULT NULL COMMENT '权限URL/接口路径',
  `method` VARCHAR(10) DEFAULT NULL COMMENT 'HTTP方法（GET、POST等）',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '权限描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 1.4 用户角色关联表
DROP TABLE IF EXISTS `tb_user_role`;
CREATE TABLE `tb_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 1.5 角色权限关联表
DROP TABLE IF EXISTS `tb_role_permission`;
CREATE TABLE `tb_role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- =============================================
-- 2. 学院班级模块（3张表）
-- =============================================

-- 2.1 学院表
DROP TABLE IF EXISTS `tb_college`;
CREATE TABLE `tb_college` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `college_code` VARCHAR(50) NOT NULL COMMENT '学院编码（唯一）',
  `college_name` VARCHAR(100) NOT NULL COMMENT '学院名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '学院简介',
  `logo` VARCHAR(500) DEFAULT NULL COMMENT '学院Logo',
  `dean` VARCHAR(50) DEFAULT NULL COMMENT '院长姓名',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '联系邮箱',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '学院地址',
  `sort_order` INT DEFAULT 0 COMMENT '排序顺序',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_college_code` (`college_code`),
  KEY `idx_college_name` (`college_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学院表';

-- 2.2 班级表
DROP TABLE IF EXISTS `tb_class`;
CREATE TABLE `tb_class` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `college_id` BIGINT NOT NULL COMMENT '所属学院ID',
  `class_code` VARCHAR(50) NOT NULL COMMENT '班级编码（唯一）',
  `class_name` VARCHAR(100) NOT NULL COMMENT '班级名称',
  `grade` INT NOT NULL COMMENT '年级（如：2020）',
  `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
  `class_type` TINYINT DEFAULT 1 COMMENT '班级类型（1-本科，2-硕士，3-博士）',
  `leader_user_id` BIGINT DEFAULT NULL COMMENT '档长用户ID',
  `member_count` INT DEFAULT 0 COMMENT '成员数量',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '班级简介',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '班级封面图',
  `notice` TEXT DEFAULT NULL COMMENT '班级公告',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_class_code` (`class_code`),
  KEY `idx_college_id` (`college_id`),
  KEY `idx_grade` (`grade`),
  KEY `idx_leader_user_id` (`leader_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='班级表';

-- 2.3 用户班级关联表
DROP TABLE IF EXISTS `tb_user_class`;
CREATE TABLE `tb_user_class` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `class_id` BIGINT NOT NULL COMMENT '班级ID',
  `join_type` TINYINT DEFAULT 1 COMMENT '加入方式（1-系统录入，2-用户申请）',
  `verify_status` TINYINT DEFAULT 1 COMMENT '审核状态（1-待审核，2-已通过，3-已拒绝）',
  `verify_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `verify_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `verify_remark` VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
  `join_time` DATETIME DEFAULT NULL COMMENT '加入时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_class` (`user_id`, `class_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_class_id` (`class_id`),
  KEY `idx_verify_status` (`verify_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户班级关联表';

-- =============================================
-- 3. 社交互动模块（4张表）
-- =============================================

-- 3.1 帖子表
DROP TABLE IF EXISTS `tb_post`;
CREATE TABLE `tb_post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '发帖用户ID',
  `class_id` BIGINT DEFAULT NULL COMMENT '所属班级ID（可为空，为空表示个人动态）',
  `content` TEXT NOT NULL COMMENT '帖子内容',
  `images` TEXT DEFAULT NULL COMMENT '图片URL列表（JSON数组格式）',
  `video_url` VARCHAR(500) DEFAULT NULL COMMENT '视频URL',
  `location` VARCHAR(255) DEFAULT NULL COMMENT '发帖地点',
  `longitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '经度',
  `latitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '纬度',
  `post_type` TINYINT DEFAULT 1 COMMENT '帖子类型（1-普通动态，2-班级动态，3-通知公告）',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶（0-否，1-是）',
  `top_time` DATETIME DEFAULT NULL COMMENT '置顶时间',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT DEFAULT 0 COMMENT '评论数',
  `share_count` INT DEFAULT 0 COMMENT '分享数',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-已删除，1-正常，2-已屏蔽）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_class_id` (`class_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_post_type` (`post_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子/动态表';

-- 3.2 帖子点赞表
DROP TABLE IF EXISTS `tb_post_like`;
CREATE TABLE `tb_post_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` BIGINT NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '点赞用户ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子点赞表';

-- 3.3 帖子评论表
DROP TABLE IF EXISTS `tb_post_comment`;
CREATE TABLE `tb_post_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `post_id` BIGINT NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '评论用户ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID（0表示顶级评论）',
  `reply_to_user_id` BIGINT DEFAULT NULL COMMENT '回复目标用户ID',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `images` TEXT DEFAULT NULL COMMENT '评论图片URL列表（JSON数组格式）',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-已删除，1-正常，2-已屏蔽）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='帖子评论表';

-- 3.4 用户关注表
DROP TABLE IF EXISTS `tb_user_follow`;
CREATE TABLE `tb_user_follow` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `follower_id` BIGINT NOT NULL COMMENT '关注者用户ID',
  `followee_id` BIGINT NOT NULL COMMENT '被关注者用户ID',
  `remark` VARCHAR(100) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follower_followee` (`follower_id`, `followee_id`),
  KEY `idx_follower_id` (`follower_id`),
  KEY `idx_followee_id` (`followee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关注表';

-- =============================================
-- 4. 名片管理模块（2张表）
-- =============================================

-- 4.1 名片表
DROP TABLE IF EXISTS `tb_business_card`;
CREATE TABLE `tb_business_card` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `card_name` VARCHAR(100) NOT NULL COMMENT '名片名称',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `company` VARCHAR(200) DEFAULT NULL COMMENT '公司名称',
  `job_title` VARCHAR(100) DEFAULT NULL COMMENT '职位',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '电话',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `wechat` VARCHAR(50) DEFAULT NULL COMMENT '微信号',
  `qq` VARCHAR(20) DEFAULT NULL COMMENT 'QQ号',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `website` VARCHAR(255) DEFAULT NULL COMMENT '网站',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像',
  `qr_code` VARCHAR(500) DEFAULT NULL COMMENT '二维码',
  `introduction` VARCHAR(500) DEFAULT NULL COMMENT '个人简介',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否为默认名片（0-否，1-是）',
  `is_public` TINYINT DEFAULT 1 COMMENT '是否公开（0-私密，1-公开）',
  `share_count` INT DEFAULT 0 COMMENT '分享次数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='名片表';

-- 4.2 名片交换记录表
DROP TABLE IF EXISTS `tb_card_exchange`;
CREATE TABLE `tb_card_exchange` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `sender_id` BIGINT NOT NULL COMMENT '发送方用户ID',
  `receiver_id` BIGINT NOT NULL COMMENT '接收方用户ID',
  `sender_card_id` BIGINT NOT NULL COMMENT '发送方名片ID',
  `receiver_card_id` BIGINT DEFAULT NULL COMMENT '接收方名片ID（互换时填写）',
  `exchange_type` TINYINT DEFAULT 1 COMMENT '交换类型（1-单向分享，2-双向交换）',
  `status` TINYINT DEFAULT 1 COMMENT '状态（1-待接收，2-已接收，3-已拒绝）',
  `message` VARCHAR(255) DEFAULT NULL COMMENT '附加消息',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='名片交换记录表';

-- =============================================
-- 5. 企业管理模块（2张表）
-- =============================================

-- 5.1 企业表
DROP TABLE IF EXISTS `tb_company`;
CREATE TABLE `tb_company` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `company_name` VARCHAR(200) NOT NULL COMMENT '企业名称',
  `company_code` VARCHAR(100) DEFAULT NULL COMMENT '企业编码/统一社会信用代码',
  `industry` VARCHAR(100) DEFAULT NULL COMMENT '所属行业',
  `company_type` VARCHAR(50) DEFAULT NULL COMMENT '企业类型',
  `scale` VARCHAR(50) DEFAULT NULL COMMENT '企业规模',
  `founded_date` DATE DEFAULT NULL COMMENT '成立日期',
  `legal_person` VARCHAR(50) DEFAULT NULL COMMENT '法人代表',
  `registered_capital` VARCHAR(50) DEFAULT NULL COMMENT '注册资本',
  `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区/县',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
  `longitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '经度',
  `latitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '纬度',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '企业邮箱',
  `website` VARCHAR(255) DEFAULT NULL COMMENT '企业网站',
  `logo` VARCHAR(500) DEFAULT NULL COMMENT '企业Logo',
  `description` TEXT DEFAULT NULL COMMENT '企业简介',
  `business_scope` TEXT DEFAULT NULL COMMENT '经营范围',
  `main_products` TEXT DEFAULT NULL COMMENT '主营业务',
  `creator_user_id` BIGINT NOT NULL COMMENT '创建人用户ID（校友）',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  KEY `idx_company_name` (`company_name`),
  KEY `idx_industry` (`industry`),
  KEY `idx_city` (`province`, `city`),
  KEY `idx_creator_user_id` (`creator_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业表';

-- 5.2 用户企业关联表
DROP TABLE IF EXISTS `tb_user_company`;
CREATE TABLE `tb_user_company` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `company_id` BIGINT NOT NULL COMMENT '企业ID',
  `relationship_type` TINYINT DEFAULT 1 COMMENT '关系类型（1-创始人，2-员工，3-投资人，4-合作伙伴）',
  `job_title` VARCHAR(100) DEFAULT NULL COMMENT '职位',
  `department` VARCHAR(100) DEFAULT NULL COMMENT '部门',
  `join_date` DATE DEFAULT NULL COMMENT '入职日期',
  `leave_date` DATE DEFAULT NULL COMMENT '离职日期',
  `is_current` TINYINT DEFAULT 1 COMMENT '是否在职（0-已离职，1-在职）',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '关系描述',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_company_id` (`company_id`),
  KEY `idx_relationship_type` (`relationship_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户企业关联表';

-- =============================================
-- 6. 活动管理模块（2张表）
-- =============================================

-- 6.1 活动表
DROP TABLE IF EXISTS `tb_activity`;
CREATE TABLE `tb_activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_name` VARCHAR(200) NOT NULL COMMENT '活动名称',
  `creator_user_id` BIGINT NOT NULL COMMENT '发起人用户ID',
  `class_id` BIGINT DEFAULT NULL COMMENT '关联班级ID（可为空）',
  `activity_type` TINYINT DEFAULT 1 COMMENT '活动类型（1-班级活动，2-校友聚会，3-行业交流，4-其他）',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '活动封面图',
  `description` TEXT NOT NULL COMMENT '活动描述',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `registration_deadline` DATETIME DEFAULT NULL COMMENT '报名截止时间',
  `province` VARCHAR(50) DEFAULT NULL COMMENT '省份',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '城市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区/县',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '活动地址',
  `longitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '经度',
  `latitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '纬度',
  `max_participants` INT DEFAULT NULL COMMENT '最大参与人数（NULL表示不限制）',
  `current_participants` INT DEFAULT 0 COMMENT '当前参与人数',
  `contact_person` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `fees` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '活动费用',
  `tags` VARCHAR(255) DEFAULT NULL COMMENT '活动标签（逗号分隔）',
  `is_public` TINYINT DEFAULT 1 COMMENT '是否公开（0-私密，1-公开）',
  `need_approval` TINYINT DEFAULT 0 COMMENT '是否需要审批（0-否，1-是）',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `status` TINYINT DEFAULT 1 COMMENT '活动状态（1-报名中，2-进行中，3-已结束，4-已取消）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
  
  PRIMARY KEY (`id`),
  KEY `idx_creator_user_id` (`creator_user_id`),
  KEY `idx_class_id` (`class_id`),
  KEY `idx_activity_type` (`activity_type`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';

-- 6.2 活动参与表
DROP TABLE IF EXISTS `tb_activity_participant`;
CREATE TABLE `tb_activity_participant` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '参与用户ID',
  `participant_status` TINYINT DEFAULT 1 COMMENT '参与状态（1-已报名，2-已签到，3-已取消，4-待审核，5-审核拒绝）',
  `guest_count` INT DEFAULT 0 COMMENT '携带人数',
  `registration_remark` VARCHAR(255) DEFAULT NULL COMMENT '报名备注',
  `approval_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
  `approval_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `approval_remark` VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
  `check_in_time` DATETIME DEFAULT NULL COMMENT '签到时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`, `user_id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_participant_status` (`participant_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动参与表';

-- =============================================
-- 初始化基础数据
-- =============================================

-- 插入初始角色数据
INSERT INTO `tb_role` (`id`, `role_code`, `role_name`, `description`, `sort_order`, `status`) VALUES
(1, 'SUPER_ADMIN', '超级管理员', '系统超级管理员，拥有所有权限', 1, 1),
(2, 'ADMIN', '管理员', '普通管理员，可以管理用户和内容', 2, 1),
(3, 'CLASS_LEADER', '档长', '班级档长，可以管理班级信息和审核入班申请', 3, 1),
(4, 'TEACHER', '教师', '教师角色', 4, 1),
(5, 'STUDENT', '学生', '学生角色', 5, 1),
(6, 'ALUMNI', '校友', '校友角色', 6, 1),
(7, 'USER', '普通用户', '普通用户，基础权限', 7, 1);

-- 插入初始权限数据
INSERT INTO `tb_permission` (`id`, `parent_id`, `permission_code`, `permission_name`, `permission_type`, `url`, `method`, `description`, `sort_order`) VALUES
-- 用户管理
(1, 0, 'user', '用户管理', 1, NULL, NULL, '用户管理模块', 1),
(2, 1, 'user:list', '查看用户列表', 2, '/api/users', 'GET', '查看用户列表', 1),
(3, 1, 'user:create', '创建用户', 2, '/api/users', 'POST', '创建新用户', 2),
(4, 1, 'user:update', '更新用户', 2, '/api/users/*', 'PUT', '更新用户信息', 3),
(5, 1, 'user:delete', '删除用户', 2, '/api/users/*', 'DELETE', '删除用户', 4),

-- 帖子管理
(10, 0, 'post', '帖子管理', 1, NULL, NULL, '帖子管理模块', 2),
(11, 10, 'post:list', '查看帖子列表', 2, '/api/posts', 'GET', '查看帖子列表', 1),
(12, 10, 'post:create', '发布帖子', 2, '/api/posts', 'POST', '发布新帖子', 2),
(13, 10, 'post:update', '更新帖子', 2, '/api/posts/*', 'PUT', '更新帖子内容', 3),
(14, 10, 'post:delete', '删除帖子', 2, '/api/posts/*', 'DELETE', '删除帖子', 4),
(15, 10, 'post:like', '点赞帖子', 2, '/api/posts/*/like', 'POST', '点赞帖子', 5),
(16, 10, 'post:comment', '评论帖子', 2, '/api/posts/*/comments', 'POST', '评论帖子', 6),

-- 班级管理
(20, 0, 'class', '班级管理', 1, NULL, NULL, '班级管理模块', 3),
(21, 20, 'class:list', '查看班级列表', 2, '/api/classes', 'GET', '查看班级列表', 1),
(22, 20, 'class:create', '创建班级', 2, '/api/classes', 'POST', '创建新班级', 2),
(23, 20, 'class:update', '更新班级', 2, '/api/classes/*', 'PUT', '更新班级信息', 3),
(24, 20, 'class:delete', '删除班级', 2, '/api/classes/*', 'DELETE', '删除班级', 4),
(25, 20, 'class:join', '加入班级', 2, '/api/classes/*/join', 'POST', '申请加入班级', 5),
(26, 20, 'class:approve', '审批入班申请', 2, '/api/classes/*/approve', 'POST', '审批入班申请', 6),

-- 活动管理
(30, 0, 'activity', '活动管理', 1, NULL, NULL, '活动管理模块', 4),
(31, 30, 'activity:list', '查看活动列表', 2, '/api/activities', 'GET', '查看活动列表', 1),
(32, 30, 'activity:create', '创建活动', 2, '/api/activities', 'POST', '创建新活动', 2),
(33, 30, 'activity:update', '更新活动', 2, '/api/activities/*', 'PUT', '更新活动信息', 3),
(34, 30, 'activity:delete', '删除活动', 2, '/api/activities/*', 'DELETE', '删除活动', 4),
(35, 30, 'activity:join', '报名参加活动', 2, '/api/activities/*/join', 'POST', '报名参加活动', 5),

-- 企业管理
(40, 0, 'company', '企业管理', 1, NULL, NULL, '企业管理模块', 5),
(41, 40, 'company:list', '查看企业列表', 2, '/api/companies', 'GET', '查看企业列表', 1),
(42, 40, 'company:create', '创建企业', 2, '/api/companies', 'POST', '创建新企业', 2),
(43, 40, 'company:update', '更新企业', 2, '/api/companies/*', 'PUT', '更新企业信息', 3),
(44, 40, 'company:delete', '删除企业', 2, '/api/companies/*', 'DELETE', '删除企业', 4);

-- 超级管理员拥有所有权限
INSERT INTO `tb_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `tb_permission` WHERE `deleted` = 0;

-- 档长权限
INSERT INTO `tb_role_permission` (`role_id`, `permission_id`) VALUES
(3, 11), (3, 12), (3, 13), (3, 15), (3, 16), -- 帖子相关
(3, 21), (3, 23), (3, 26), -- 班级相关
(3, 31), (3, 32); -- 活动相关

-- 普通用户权限
INSERT INTO `tb_role_permission` (`role_id`, `permission_id`) VALUES
(7, 11), (7, 12), (7, 15), (7, 16), -- 帖子相关
(7, 21), (7, 25), -- 班级相关
(7, 31), (7, 35), -- 活动相关
(7, 41); -- 查看企业

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================
-- 脚本执行完成
-- =============================================

SELECT '数据库初始化完成！' AS message;
SELECT CONCAT('共创建 ', COUNT(*), ' 张表') AS table_count FROM information_schema.tables WHERE table_schema = 'smart_alumni_db';

