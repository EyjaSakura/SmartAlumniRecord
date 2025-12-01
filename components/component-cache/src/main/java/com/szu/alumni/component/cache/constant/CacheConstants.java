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


    // =====================================Kafka相关=========================================

    /**
     * Kafka消息待同步标记前缀
     */
    public static final String KAFKA_PENDING_SYNC_PREFIX = CACHE_PREFIX + "kafka:pending:sync:";

    /**
     * 待同步点赞标记集合（Set类型）
     */
    public static final String KAFKA_PENDING_SYNC_LIKE = KAFKA_PENDING_SYNC_PREFIX + "like";

    /**
     * 待同步浏览标记集合（Set类型）
     */
    public static final String KAFKA_PENDING_SYNC_VIEW = KAFKA_PENDING_SYNC_PREFIX + "view";


    // =====================================业务缓存键=========================================
    public static final String USER_PERMISSION_STRING_KEY = USER_CACHE_PREFIX + "permission:";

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
}

