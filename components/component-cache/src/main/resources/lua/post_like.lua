-- 帖子点赞 Lua 脚本
-- 功能：原子性地执行点赞操作，包括：
--   1. 设置 Bitmap 标记用户已点赞
--   2. 增加帖子点赞计数
--   3. 将帖子ID添加到用户点赞集合
--
-- KEYS[1]: post:like:bitmap:{postId} - 帖子点赞位图
-- KEYS[2]: post:like:count:{postId}  - 帖子点赞计数
-- KEYS[3]: user:like:posts:{userId}  - 用户点赞的帖子集合
--
-- ARGV[1]: userId (偏移量)
-- ARGV[2]: postId
--
-- 返回值：
--   1 - 点赞成功
--   0 - 已经点赞过，操作失败
--  -1 - 参数错误

-- 参数校验
if #KEYS ~= 3 or #ARGV ~= 2 then
    return -1
end

local bitmapKey = KEYS[1]
local countKey = KEYS[2]
local userLikeSetKey = KEYS[3]
local userId = tonumber(ARGV[1])
local postId = tonumber(ARGV[2])

-- 检查用户是否已点赞
local hasLiked = redis.call('GETBIT', bitmapKey, userId)
if hasLiked == 1 then
    return 0
end

-- 执行点赞操作
redis.call('SETBIT', bitmapKey, userId, 1)
redis.call('INCR', countKey)
redis.call('SADD', userLikeSetKey, postId)

return 1

