-- 帖子检查点赞状态并返回统计信息 Lua 脚本
-- 功能：批量查询帖子的点赞状态和点赞数
--
-- KEYS[1]: post:like:bitmap:{postId} - 帖子点赞位图
-- KEYS[2]: post:like:count:{postId}  - 帖子点赞计数
--
-- ARGV[1]: userId (偏移量)
--
-- 返回值：
--   数组 [isLiked, likeCount]
--   isLiked   - 0/1 表示用户是否点赞
--   likeCount - 点赞总数

-- 参数校验
if #KEYS ~= 2 or #ARGV ~= 1 then
    return {-1, -1}
end

local bitmapKey = KEYS[1]
local countKey = KEYS[2]
local userId = tonumber(ARGV[1])

-- 查询用户是否点赞
local isLiked = redis.call('GETBIT', bitmapKey, userId)

-- 查询点赞总数
local likeCount = tonumber(redis.call('GET', countKey) or 0)

return {isLiked, likeCount}

