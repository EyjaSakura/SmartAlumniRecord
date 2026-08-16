-- =============================================================================
-- 积分规则种子数据（仅本地 / 测试环境）
-- =============================================================================
-- 用途：为本机 smart_alumni_db 配置以下启用规则
--   P0:
--     register          注册奖励 +100（终身一次）
--     invite_success    邀请人奖励 +50（每成功邀请 1 人一次）
--     invitee_reward    被邀请人奖励 +50（终身一次）
--     post_like         点赞奖励 +1（每日最多 20 次）
--   P1（预扣 / 结算 / 退款）:
--     friend_add_cost   发送好友申请时发起方预扣 -10
--     friend_add_reward 接收方同意时 +10
--     friend_add_refund 拒绝或发起方撤销时退回发起方 +10
--   P2（打赏；score 为占位，实际金额由业务 changeScoreOverride 覆盖）:
--     post_tip          打赏人扣分（占位 -1）
--     post_tip_income   作者收款（占位 +1）
--     一帖一用户一次由业务表约束，不用 limit_type=3（否则全站只能打赏一次）
--   P2-2（积分帖解锁；score 为占位，实际金额取帖子 unlock_score）:
--     post_unlock         解锁人扣分（占位 -1）
--     post_unlock_income  作者收款（占位 +1）
-- 警告：请勿对线上库（如 49.235.189.33）执行本脚本
-- 目标示例：mysql -h 127.0.0.1 -P 3306 -u root -p --default-character-set=utf8mb4 smart_alumni_db < seed_invite_score_rules_local.sql
-- =============================================================================

USE smart_alumni_db;

INSERT INTO tb_score_rule
  (action_code, action_name, score, limit_type, daily_max_times, status, sort, remark)
VALUES
  ('register', '注册奖励', 100, 3, 0, 1, 0, '用户注册奖励，终身一次'),
  ('invite_success', '邀请成功奖励', 50, 0, 0, 1, 0, '邀请人每成功邀请1人+50'),
  ('invitee_reward', '被邀请认证通过奖励', 50, 3, 0, 1, 0, '被邀请人认证通过+50，终身一次'),
  ('post_like', '点赞奖励', 1, 2, 20, 1, 0, '点赞帖子+1，每日最多20次'),
  ('friend_add_cost', '加好友发起方预扣', -10, 0, 0, 1, 0, '发送好友申请时发起方-10，余额不足则拒发'),
  ('friend_add_reward', '加好友接收方奖励', 10, 0, 0, 1, 0, '接收方同意加好友时+10'),
  ('friend_add_refund', '加好友预扣退回', 10, 0, 0, 1, 0, '接收方拒绝或发起方撤销PENDING申请时退回+10'),
  ('post_tip', '帖子打赏扣分', -1, 0, 0, 1, 0, '打赏人扣分；实际金额由业务覆盖，规则分值为符号占位'),
  ('post_tip_income', '帖子打赏收款', 1, 0, 0, 1, 0, '作者收款；实际金额由业务覆盖，规则分值为符号占位'),
  ('post_unlock', '积分帖解锁扣分', -1, 0, 0, 1, 0, '解锁人扣分；实际金额取帖子定价，规则分值为符号占位'),
  ('post_unlock_income', '积分帖解锁收款', 1, 0, 0, 1, 0, '作者收款；实际金额取帖子定价，规则分值为符号占位')
ON DUPLICATE KEY UPDATE
  action_name = VALUES(action_name),
  score = VALUES(score),
  limit_type = VALUES(limit_type),
  daily_max_times = VALUES(daily_max_times),
  status = VALUES(status),
  sort = VALUES(sort),
  remark = VALUES(remark),
  deleted = 0;
