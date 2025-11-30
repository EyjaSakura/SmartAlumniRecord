-- 帖子取消点赞 Lua 脚本
-- 功能：原子性地执行取消点赞操作，包括：
--   1. 清除 Bitmap 标记
--   2. 减少帖子点赞计数
--   3. 从用户点赞集合中移除帖子ID
--
-- KEYS[1]: post:like:bitmap:{postId} - 帖子点赞位图
-- KEYS[2]: post:like:count:{postId}  - 帖子点赞计数
-- KEYS[3]: user:like:posts:{userId}  - 用户点赞的帖子集合
--
-- ARGV[1]: userId (偏移量)
-- ARGV[2]: postId
--
-- 返回值：
--   1 - 取消点赞成功
--   0 - 未点赞过，操作失败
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
if hasLiked == 0 then
    return 0
end

-- 执行取消点赞操作
redis.call('SETBIT', bitmapKey, userId, 0)

-- 减少点赞数，但不允许小于0
local currentCount = tonumber(redis.call('GET', countKey) or 0)
if currentCount > 0 then
    redis.call('DECR', countKey)
end

redis.call('SREM', userLikeSetKey, postId)

return 1

