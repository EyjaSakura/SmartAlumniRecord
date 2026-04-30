-- 身份认证功能数据库建表语句
-- 数据库：alumni
-- 创建时间：2025-12-11

-- ----------------------------
-- 表 1: 用户认证表
-- 描述：记录用户的认证状态和认证次数
-- ----------------------------
DROP TABLE IF EXISTS `user_auth`;
CREATE TABLE `user_auth` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户 ID',
  `auth_status` varchar(20) NOT NULL DEFAULT 'UNVERIFIED' COMMENT '认证状态：UNVERIFIED-未认证，PENDING-待审核，VERIFIED-已认证',
  `attempt_count` int(11) NOT NULL DEFAULT '0' COMMENT '累计发起认证次数（包括被拒绝后重新发起）',
  `max_attempts` int(11) NOT NULL DEFAULT '3' COMMENT '允许的最大认证次数，默认 3 次',
  `current_request_id` bigint(20) NOT NULL DEFAULT '0' COMMENT '当前进行中的认证请求 ID（状态为 PENDING 时有效），0 表示无正在处理的认证请求',
  `verified_time` datetime DEFAULT NULL COMMENT '认证通过时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`) COMMENT '用户 ID 唯一索引 - 一个用户只能有一条认证记录'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户认证表';

-- ----------------------------
-- 表 2: 认证请求表
-- 描述：记录用户提交的认证申请及审核结果
-- ----------------------------
DROP TABLE IF EXISTS `tb_auth_request`;
CREATE TABLE `tb_auth_request` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` bigint(20) NOT NULL COMMENT '发起认证的用户 ID',
  `status` varchar(20) NOT NULL COMMENT '请求状态：PENDING-待审核，APPROVED-已通过，REJECTED-已拒绝',
  `identity` tinyint(4) NOT NULL COMMENT '认证身份：1-学生，2-教师，3-校友',
  `info` json DEFAULT NULL COMMENT '上传的认证信息（各种图片，以列表形式存储 url）',
  `reviewer_id` bigint(20) DEFAULT NULL COMMENT '审核管理员 ID',
  `reject_reason` varchar(500) DEFAULT NULL COMMENT '拒绝原因（status 为 REJECTED 时必填）',
  `reviewed_time` datetime DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`) COMMENT '用户 ID 索引 - 用于查询用户的认证请求',
  KEY `idx_status` (`status`) COMMENT '状态索引 - 用于按状态筛选',
  KEY `idx_identity` (`identity`) COMMENT '身份索引 - 用于按身份筛选',
  KEY `idx_create_time` (`create_time`) COMMENT '创建时间索引 - 用于时间排序'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='认证请求表';

-- ----------------------------
-- 初始化数据（可选）
-- ----------------------------

-- 示例：插入一条用户认证记录（未认证状态）
INSERT INTO `user_auth` (`user_id`, `auth_status`, `attempt_count`, `max_attempts`, `current_request_id`) 
VALUES (100, 'UNVERIFIED', 0, 3, 0);

-- 示例：插入一条认证请求（待审核状态）
INSERT INTO `tb_auth_request` (`user_id`, `status`, `identity`, `info`) 
VALUES (100, 'PENDING', 1, '["http://example.com/student_card.jpg", "http://example.com/id_card.jpg"]');

-- 示例：插入一条已通过的认证请求
INSERT INTO `tb_auth_request` (`user_id`, `status`, `identity`, `info`, `reviewer_id`, `reject_reason`, `reviewed_time`) 
VALUES (101, 'APPROVED', 2, '["http://example.com/teacher_card.jpg"]', 1, NULL, NOW());

-- 示例：更新用户认证状态为已认证
UPDATE `user_auth` 
SET `auth_status` = 'VERIFIED', 
    `current_request_id` = 0, 
    `verified_time` = NOW() 
WHERE `user_id` = 101;

-- ----------------------------
-- 常用查询 SQL 示例
-- ----------------------------

-- 1. 查询用户的认证状态
SELECT * FROM user_auth WHERE user_id = ?;

-- 2. 查询用户的所有认证请求
SELECT * FROM tb_auth_request WHERE user_id = ? ORDER BY create_time DESC;

-- 3. 查询用户当前进行中的认证请求
SELECT * FROM tb_auth_request WHERE user_id = ? AND status = 'PENDING';

-- 4. 分页查询待审核的认证请求（管理端）
SELECT * FROM tb_auth_request 
WHERE status = 'PENDING' 
ORDER BY create_time DESC 
LIMIT ?, ?;

-- 5. 分页查询认证请求（多条件筛选）
SELECT * FROM tb_auth_request 
WHERE 1=1
  AND (? IS NULL OR user_id = ?)  -- 按用户 ID 筛选
  AND (? IS NULL OR status = ?)   -- 按状态筛选
  AND (? IS NULL OR identity = ?) -- 按身份筛选
ORDER BY create_time DESC 
LIMIT ?, ?;

-- 6. 统计各状态的认证请求数量
SELECT status, COUNT(*) as count 
FROM tb_auth_request 
GROUP BY status;

-- 7. 统计各身份的认证请求数量
SELECT identity, COUNT(*) as count 
FROM tb_auth_request 
GROUP BY identity;

-- 8. 查询用户的认证通过时间
SELECT verified_time FROM user_auth WHERE user_id = ? AND auth_status = 'VERIFIED';

-- 9. 查询待审核的认证请求数量
SELECT COUNT(*) FROM tb_auth_request WHERE status = 'PENDING';

-- 10. 查询某管理员审核的认证请求数量
SELECT COUNT(*) FROM tb_auth_request WHERE reviewer_id = ?;

-- ----------------------------
-- 数据维护 SQL
-- ----------------------------

-- 更新认证请求状态为已通过
UPDATE tb_auth_request 
SET status = 'APPROVED', 
    reviewer_id = ?, 
    reviewed_time = NOW() 
WHERE id = ?;

-- 更新认证请求状态为已拒绝
UPDATE tb_auth_request 
SET status = 'REJECTED', 
    reviewer_id = ?, 
    reject_reason = ?, 
    reviewed_time = NOW() 
WHERE id = ?;

-- 更新用户认证状态为已认证
UPDATE user_auth 
SET auth_status = 'VERIFIED', 
    current_request_id = 0, 
    verified_time = NOW() 
WHERE user_id = ?;

-- 更新用户认证状态为未认证（审核拒绝后）
UPDATE user_auth 
SET auth_status = 'UNVERIFIED', 
    current_request_id = 0 
WHERE user_id = ?;

-- 重置用户认证次数（管理员操作）
UPDATE user_auth 
SET attempt_count = 0 
WHERE user_id = ?;

-- 查询认证次数达到上限的用户
SELECT * FROM user_auth WHERE attempt_count >= max_attempts;

-- 查询超过 N 天未审核的认证请求
SELECT * FROM tb_auth_request 
WHERE status = 'PENDING' 
  AND create_time < DATE_SUB(NOW(), INTERVAL ? DAY);

-- 清理已删除用户的认证记录（谨慎使用）
DELETE ua, tar 
FROM user_auth ua
LEFT JOIN tb_auth_request tar ON ua.user_id = tar.user_id
WHERE ua.user_id = ?;

-- ----------------------------
-- 统计报表 SQL
-- ----------------------------

-- 每日认证请求统计
SELECT 
    DATE(create_time) as date,
    COUNT(*) as total_count,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) as approved_count,
    SUM(CASE WHEN status = 'REJECTED' THEN 1 ELSE 0 END) as rejected_count
FROM tb_auth_request
GROUP BY DATE(create_time)
ORDER BY date DESC;

-- 各身份认证通过率统计
SELECT 
    identity,
    COUNT(*) as total_count,
    SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) as approved_count,
    ROUND(SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) as approval_rate
FROM tb_auth_request
GROUP BY identity;

-- 管理员审核工作量统计
SELECT 
    reviewer_id,
    COUNT(*) as total_count,
    SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) as approved_count,
    SUM(CASE WHEN status = 'REJECTED' THEN 1 ELSE 0 END) as rejected_count
FROM tb_auth_request
WHERE reviewer_id IS NOT NULL
GROUP BY reviewer_id;

-- 用户认证状态分布
SELECT 
    auth_status,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM user_auth), 2) as percentage
FROM user_auth
GROUP BY auth_status;

-- ----------------------------
-- 性能优化建议
-- ----------------------------
-- 1. user_auth 表的 user_id 字段已建立唯一索引，查询性能好
-- 2. tb_auth_request 表的 user_id, status, identity 字段已建立索引
-- 3. 对于大量历史数据，考虑按时间分表或归档
-- 4. 定期清理已拒绝超过 N 天的认证请求（可选）
-- 5. 监控待审核请求数量，及时提醒管理员处理
