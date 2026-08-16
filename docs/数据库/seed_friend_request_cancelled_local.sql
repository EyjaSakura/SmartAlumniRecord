-- =============================================================================
-- 好友申请状态增加 CANCELLED（仅本地 / 测试环境）
-- =============================================================================
-- 用途：为已有库的 tb_friend_request.request_status 追加 'CANCELLED'
-- 警告：请勿对线上库随意执行；执行前请自行确认环境
-- 目标示例：mysql -h 127.0.0.1 -P 3306 -u root -p --default-character-set=utf8mb4 smart_alumni_db < seed_friend_request_cancelled_local.sql
-- =============================================================================

USE smart_alumni_db;

ALTER TABLE tb_friend_request
  MODIFY COLUMN `request_status`
    enum('PENDING','ACCEPTED','REJECTED','EXPIRED','CANCELLED')
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
    NULL DEFAULT 'PENDING'
    COMMENT '请求状态(\'PENDING\' - 待处理,\'ACCEPTED\' - 已接受,\'REJECTED\' - 已拒绝,\'EXPIRED\' - 已过期,\'CANCELLED\' - 已撤销)';
