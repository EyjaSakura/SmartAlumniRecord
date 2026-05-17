package com.szu.alumni.component.cache.constant;

/**
 * 缓存键常量
 * 定义系统中使用的缓存键前缀
 * 
 * @author SmartAlumniRecord
 */
public class CacheConstants {

    // =====================================缓存前缀=========================================
    /**
     * 缓存键前缀
     */
    public static final String CACHE_PREFIX = "alumni:";

    /**
     * 用户缓存键前缀
     */
    public static final String USER_CACHE_PREFIX = CACHE_PREFIX + "user:";

    /**
     * Token缓存键前缀
     */
    public static final String TOKEN_CACHE_PREFIX = CACHE_PREFIX + "token:";

    /**
     * 验证码缓存键前缀
     */
    public static final String CAPTCHA_CACHE_PREFIX = CACHE_PREFIX + "captcha:";

    /**
     * 帖子缓存键前缀
     */
    public static final String POST_CACHE_PREFIX = CACHE_PREFIX + "post:";

    /**
     * 行业分类缓存键前缀
     */
    public static final String INDUSTRY_CACHE_PREFIX = CACHE_PREFIX + "industry:";

    /**
     * 模板缓存键前缀
     */
    public static final String TEMPLATE_CACHE_PREFIX = CACHE_PREFIX + "template:";

    /**
     * 锁键前缀
     */
    public static final String LOCK_CACHE_PREFIX = CACHE_PREFIX + "lock:";


    // =====================================锁前缀=========================================

    /**
     * 用户注册锁前缀（用于用户注册时的分布式锁，防止重复注册）
     */
    public static final String USER_REGISTER_LOCK_PREFIX = LOCK_CACHE_PREFIX + "user:register:";

    /**
     * 帖子详情锁前缀
     */
    public static final String POST_DETAIL_LOCK_PREFIX = LOCK_CACHE_PREFIX + "post:detail:";

    /**
     * 帖子升级为热帖的锁前缀（用于冷帖升级为热帖时的分布式锁，防止并发问题）
     */
    public static final String POST_PROMOTE_LOCK_PREFIX = LOCK_CACHE_PREFIX + "post:promote:";

    /**
     * 用户积分变更锁前缀（用于积分变更并发控制）
     */
    public static final String SCORE_USER_LOCK_PREFIX = LOCK_CACHE_PREFIX + "score:user:";


    // =====================================业务缓存键=========================================
    public static final String USER_PERMISSION_STRING_KEY = USER_CACHE_PREFIX + "permission:";

    /**
     * 用户积分每日限次计数前缀
     */
    public static final String SCORE_LIMIT_DAILY_PREFIX = CACHE_PREFIX + "score:limit:";

    /**
     * 帖子点赞相关键前缀
     */
    public static final String POST_LIKE_CACHE_PREFIX = POST_CACHE_PREFIX + "like:";
    
    /**
     * 帖子点赞数键前缀（String类型）
     */
    public static final String POST_LIKE_COUNT_PREFIX = POST_LIKE_CACHE_PREFIX + "count:";
    
    /**
     * 帖子点赞位图键前缀（Bitmap类型）
     */
    public static final String POST_LIKE_BITMAP_PREFIX = POST_LIKE_CACHE_PREFIX + "bitmap:";
    
    /**
     * 用户点赞帖子集合键前缀（Set类型）
     */
    public static final String USER_LIKE_POSTS_PREFIX = USER_CACHE_PREFIX + "like:posts:";
    
    /**
     * 帖子浏览量键前缀（String类型）
     */
    public static final String POST_VIEW_COUNT_PREFIX = POST_CACHE_PREFIX + "view:";
    
    /**
     * 用户浏览历史键前缀（ZSet类型）
     */
    public static final String USER_VIEW_HISTORY_PREFIX = USER_CACHE_PREFIX + "view:history:";

    /**
     * 帖子详情缓存键前缀
     */
    public static final String POST_DETAIL_CACHE_PREFIX = POST_CACHE_PREFIX + "detail:";

    /**
     * 热帖位图键（Bitmap类型，用于标记哪些帖子是热帖）
     * offset为postId，value为1表示热帖，0表示冷帖
     */
    public static final String HOT_POST_BITMAP_KEY = POST_CACHE_PREFIX + "hot:bitmap";

    /**
     * Redis GEO Key - 存储所有用户的位置
     */
    public static final String GEO_KEY = CacheConstants.CACHE_PREFIX + "location:geo";

    /**
     * 行业分类树缓存键前缀（按第一层大类分片）
     * 例如：alumni:industry:tree:A
     */
    public static final String INDUSTRY_TREE_PREFIX = INDUSTRY_CACHE_PREFIX + "tree:";

    // =====================================推荐系统缓存键=========================================

    /**
     * 推荐系统缓存键前缀
     */
    public static final String RECOMMEND_CACHE_PREFIX = CACHE_PREFIX + "recommend:";

    /**
     * 推荐帖子缓存键前缀
     */
    public static final String RECOMMEND_POSTS_PREFIX = RECOMMEND_CACHE_PREFIX + "posts:";

    /**
     * 热门帖子缓存键
     */
    public static final String HOT_POSTS_CACHE_KEY = RECOMMEND_CACHE_PREFIX + "hot:posts:recent";

    /**
     * 标签向量缓存键前缀
     */
    public static final String TAG_VECTOR_PREFIX = RECOMMEND_CACHE_PREFIX + "tag:vector:";

    /**
     * 帖子向量缓存键前缀
     */
    public static final String POST_VECTOR_PREFIX = RECOMMEND_CACHE_PREFIX + "post:vector:";

    /**
     * 用户向量缓存键前缀
     */
    public static final String USER_VECTOR_PREFIX = RECOMMEND_CACHE_PREFIX + "user:vector:";

    /**
     * 用户画像兴趣向量缓存键前缀（JSON格式，用于召回/精排读取，区别于RedisStack二进制向量）
     */
    public static final String USER_PROFILE_VECTOR_PREFIX = RECOMMEND_CACHE_PREFIX + "user:profile:vector:";

    /**
     * 用户标签偏好缓存键前缀
     */
    public static final String USER_PROFILE_TAGS_PREFIX = RECOMMEND_CACHE_PREFIX + "user:profile:tags:";

    /**
     * 用户帖子类型偏好缓存键前缀
     */
    public static final String USER_PROFILE_POST_TYPE_PREFIX = RECOMMEND_CACHE_PREFIX + "user:profile:post:type:";

    /**
     * 模板详情缓存键前缀
     * 例如：alumni:template:detail:ACTIVITY
     */
    public static final String TEMPLATE_DETAIL_PREFIX = TEMPLATE_CACHE_PREFIX + "detail:";

    // =====================================缓存过期时间=========================================

    /**
     * 缓存过期时间（秒）
     */
    public static class ExpireTime {
        /**
         * 用户缓存过期时间：30分钟
         */
        public static final long USER_EXPIRE = 30 * 60;

        /**
         * Token缓存过期时间：7天
         */
        public static final long TOKEN_EXPIRE = 7 * 24 * 60 * 60;

        /**
         * 验证码过期时间：5分钟
         */
        public static final long CAPTCHA_EXPIRE = 5 * 60;

        /**
         * 帖子缓存过期时间：5分钟
         */
        public static final long POST_EXPIRE = 5 * 60;
        
        /**
         * 帖子点赞数缓存过期时间：7天
         */
        public static final long POST_LIKE_COUNT_EXPIRE = 7 * 24 * 60 * 60;
        
        /**
         * 帖子点赞位图过期时间：7天
         */
        public static final long POST_LIKE_BITMAP_EXPIRE = 7 * 24 * 60 * 60;
        
        /**
         * 用户点赞列表过期时间：30天
         */
        public static final long USER_LIKE_POSTS_EXPIRE = 30 * 24 * 60 * 60;
        
        /**
         * 帖子浏览量过期时间：7天
         */
        public static final long POST_VIEW_COUNT_EXPIRE = 7 * 24 * 60 * 60;
        
        /**
         * 用户浏览历史过期时间：90天
         */
        public static final long USER_VIEW_HISTORY_EXPIRE = 90 * 24 * 60 * 60;

        /**
         * 用户位置缓存过期时间：30天
         */
        public static final long LOCATION_CACHE_EXPIRE = 30 * 24 * 60 * 60;

        /**
         * 行业分类树缓存过期时间：30天（1个月）
         */
        public static final long INDUSTRY_TREE_EXPIRE = 30 * 24 * 60 * 60;

        /**
         * 模板详情缓存过期时间：7天
         */
        public static final long TEMPLATE_DETAIL_EXPIRE = 7 * 24 * 60 * 60;

        /**
         * 热帖位图过期时间：永不过期（持久化存储）
         */
        public static final long HOT_POST_BITMAP_EXPIRE = -1;

        /**
         * 推荐帖子缓存过期时间：30分钟
         */
        public static final long RECOMMEND_POSTS_EXPIRE = 30 * 60;

        /**
         * 热门帖子缓存过期时间：1小时
         */
        public static final long HOT_POSTS_EXPIRE = 60 * 60;

        /**
         * 标签向量缓存过期时间：永不过期
         */
        public static final long TAG_VECTOR_EXPIRE = -1;

        /**
         * 帖子向量缓存过期时间：7天
         */
        public static final long POST_VECTOR_EXPIRE = 7 * 24 * 60 * 60;

        /**
         * 用户向量缓存过期时间：7天
         */
        public static final long USER_VECTOR_EXPIRE = 7 * 24 * 60 * 60;

        /**
         * 用户画像（兴趣向量、标签偏好、类型偏好）缓存过期时间：1小时
         */
        public static final long USER_PROFILE_EXPIRE = 60 * 60;
    }

    /**
     * 生成用户缓存键
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getUserCacheKey(Long userId) {
        return USER_CACHE_PREFIX + userId;
    }

    /**
     * 生成Token缓存键
     *
     * @param token Token值
     * @return 缓存键
     */
    public static String getTokenCacheKey(String token) {
        return TOKEN_CACHE_PREFIX + token;
    }

    /**
     * 生成验证码缓存键
     *
     * @param key 验证码标识（如手机号或邮箱）
     * @return 缓存键
     */
    public static String getCaptchaCacheKey(String key) {
        return CAPTCHA_CACHE_PREFIX + key;
    }

    /**
     * 生成帖子缓存键
     *
     * @param postId 帖子ID
     * @return 缓存键
     */
    public static String getPostCacheKey(Long postId) {
        return POST_CACHE_PREFIX + postId;
    }

    /**
     * 生成用户注册锁缓存键
     */
    public static String getUserRegisterLockCacheKey(String username) {
        return USER_REGISTER_LOCK_PREFIX + username;
    }

    /**
     * 生成用户权限缓存键
     * @param userId
     * @return
     */
    public static String getUserPermissionCacheKey(Long userId) {
        return USER_PERMISSION_STRING_KEY + userId;
    }

    /**
     * 生成用户Token缓存键（单设备模式）
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getUserTokenKey(Long userId) {
        return USER_CACHE_PREFIX + "token:" + userId;
    }

    /**
     * Token反向索引缓存键
     *
     * @param token Token值
     * @return 缓存键
     */
    public static String getTokenUserKey(String token) {
        return TOKEN_CACHE_PREFIX + "user:" + token;
    }

    /**
     * 用户设备列表缓存键（多设备模式）
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getUserDevicesKey(Long userId) {
        return USER_CACHE_PREFIX + "devices:" + userId;
    }

    /**
     * 设备详情缓存键（多设备模式）
     *
     * @param userId   用户ID
     * @param deviceId 设备ID
     * @return 缓存键
     */
    public static String getDeviceKey(Long userId, String deviceId) {
        return USER_CACHE_PREFIX + "device:" + userId + ":" + deviceId;
    }

    /**
     * 帖子点赞用户集合缓存键（Set类型，用于兼容旧逻辑）
     */
    public static String getPostLikeCacheKey(Long postId) {
        return POST_LIKE_CACHE_PREFIX + postId;
    }
    
    /**
     * 帖子点赞数缓存键
     */
    public static String getPostLikeCountKey(Long postId) {
        return POST_LIKE_COUNT_PREFIX + postId;
    }
    
    /**
     * 帖子点赞位图缓存键
     */
    public static String getPostLikeBitmapKey(Long postId) {
        return POST_LIKE_BITMAP_PREFIX + postId;
    }
    
    /**
     * 用户点赞帖子集合缓存键
     */
    public static String getUserLikePostsKey(Long userId) {
        return USER_LIKE_POSTS_PREFIX + userId;
    }
    
    /**
     * 帖子浏览量缓存键
     */
    public static String getPostViewCountKey(Long postId) {
        return POST_VIEW_COUNT_PREFIX + postId;
    }
    
    /**
     * 用户浏览历史缓存键
     */
    public static String getUserViewHistoryKey(Long userId) {
        return USER_VIEW_HISTORY_PREFIX + userId;
    }

    /**
     * 帖子详情缓存键
     */
    public static String getPostDetailCacheKey(Long postId) {
        return POST_DETAIL_CACHE_PREFIX + postId;
    }

    /**
     * 帖子详情锁键
     */
    public static String getPostDetailLockCacheKey(Long postId) {
        return POST_DETAIL_LOCK_PREFIX + postId;
    }

    /**
     * 帖子升级为热帖的锁键（用于冷帖升级为热帖时的分布式锁）
     * 
     * @param postId 帖子ID
     * @return 锁键
     */
    public static String getPostPromoteLockKey(Long postId, String operation) {
        return POST_PROMOTE_LOCK_PREFIX + operation + postId;
    }

    /**
     * 生成用户积分并发锁键
     *
     * @param userId 用户ID
     * @return 锁键
     */
    public static String getScoreUserLockKey(Long userId) {
        return SCORE_USER_LOCK_PREFIX + userId;
    }

    /**
     * 生成用户积分每日限次计数键
     *
     * @param userId 用户ID
     * @param actionCode 行为标识
     * @param dateKey 日期键（yyyyMMdd）
     * @return 限次计数键
     */
    public static String getScoreDailyLimitKey(Long userId, String actionCode, String dateKey) {
        return SCORE_LIMIT_DAILY_PREFIX + userId + ":" + actionCode + ":" + dateKey;
    }

    /**
     * 生成行业分类树缓存键（按第一层大类分片）
     * 
     * @param topLevelCode 第一层大类代码（A-T）
     * @return 缓存键
     */
    public static String getIndustryTreeCacheKey(String topLevelCode) {
        return INDUSTRY_TREE_PREFIX + topLevelCode;
    }

    /**
     * 获取热帖位图键
     * 
     * @return 热帖位图键
     */
    public static String getHotPostBitmapKey() {
        return HOT_POST_BITMAP_KEY;
    }

    /**
     * 生成模板详情缓存键
     *
     * @param templateCode 模板编码
     * @return 缓存键
     */
    public static String getTemplateDetailCacheKey(String templateCode) {
        return TEMPLATE_DETAIL_PREFIX + templateCode;
    }

    /**
     * 生成推荐帖子缓存键
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getRecommendPostsKey(Long userId) {
        return RECOMMEND_POSTS_PREFIX + userId;
    }

    /**
     * 生成标签向量缓存键
     *
     * @param tag 标签名称
     * @return 缓存键
     */
    public static String getTagVectorKey(String tag) {
        return TAG_VECTOR_PREFIX + tag;
    }

    /**
     * 生成帖子向量缓存键
     *
     * @param postId 帖子ID
     * @return 缓存键
     */
    public static String getPostVectorKey(Long postId) {
        return POST_VECTOR_PREFIX + postId;
    }

    /**
     * 生成用户向量缓存键
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getUserVectorKey(Long userId) {
        return USER_VECTOR_PREFIX + userId;
    }

    /**
     * 生成用户画像兴趣向量缓存键（JSON格式，1小时有效）
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getUserProfileVectorKey(Long userId) {
        return USER_PROFILE_VECTOR_PREFIX + userId;
    }

    /**
     * 生成用户标签偏好缓存键（1小时有效）
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getUserProfileTagsKey(Long userId) {
        return USER_PROFILE_TAGS_PREFIX + userId;
    }

    /**
     * 生成用户帖子类型偏好缓存键（1小时有效）
     *
     * @param userId 用户ID
     * @return 缓存键
     */
    public static String getUserProfilePostTypeKey(Long userId) {
        return USER_PROFILE_POST_TYPE_PREFIX + userId;
    }
}

