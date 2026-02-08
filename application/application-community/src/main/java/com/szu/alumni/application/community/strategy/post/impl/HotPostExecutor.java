package com.szu.alumni.application.community.strategy.post.impl;

import cn.hutool.core.bean.BeanUtil;
import com.szu.alumni.application.community.schedule.PromoteColdPostTask;
import com.szu.alumni.application.community.strategy.post.PostExecutor;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.PostActionEnum;
import com.szu.alumni.component.common.enums.PostHeadEnum;
import com.szu.alumni.component.kafka.post.producer.PostKafkaProducer;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * 热帖执行器
 * 热帖使用Redis缓存，提供高性能读写
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HotPostExecutor implements PostExecutor {

    private final PostDao postDao;
    private final UserDao userDao;
    private final PostLikeDao postLikeDao;
    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;
    private final PostKafkaProducer postKafkaProducer;
    private final PromoteColdPostTask promoteColdPostTask;
    private final RedissonLockTemplate redissonLockTemplate;

    @Override
    public PostHeadEnum getPostHead() {
        return PostHeadEnum.HOT_POST;
    }

    @Override
    public PostDetailResponse getPostDetail(Long postId, Long userId, 
                                           BiFunction<String, Map<String, String>, Map<String, TemplateFieldInfo>> extendedFieldsConverter) {
        // 构建缓存Key
        String cacheKey = CacheConstants.getPostDetailCacheKey(postId);
        String likeKey = CacheConstants.getPostLikeCountKey(postId);

        // 尝试从缓存获取
        PostDetailResponse cachedDetail = redisClient.get(cacheKey, PostDetailResponse.class);
        
        // 缓存未命中，从数据库获取并缓存
        if (cachedDetail == null) {
            cachedDetail = redissonLockTemplate.tryExecuteWithLock(
                    CacheConstants.getPostDetailLockCacheKey(postId),
                    500L,
                    () -> rebuildPostDetailFromDb(cacheKey, postId, extendedFieldsConverter),
                    () -> redisClient.get(cacheKey, PostDetailResponse.class)
            );
        }

        // 获取点赞数（从Redis）
        Integer likeCount = redisClient.get(likeKey, Integer.class);

        // 填充详情信息
        cachedDetail
                .setIsLiked(checkIsLiked(postId, userId))
                .setLikeCount(likeCount != null ? likeCount : cachedDetail.getLikeCount());

        log.debug("热帖详情查询成功：postId={}, likeCount={}", postId, likeCount);
        
        return cachedDetail;
    }

    @Override
    public void likePost(Long postId, Long userId) {
        // 确保Redis中有点赞数数据（防止升级过程中缓存缺失）
        ensurePostLikeDataInRedis(postId);
        
        // 执行Redis Lua脚本进行点赞（原子性操作）
        Integer result = redisClient.likePost(postId, userId);
        
        // 判断操作结果
        AssertUtil.isTrue(result == 1, ResultCode.POST_LIKE_ERROR);

        // 发送点赞消息到 Kafka
        postKafkaProducer.sendLikeMessage(postId, userId, PostActionEnum.LIKE);
        
        // 记录日志
        log.info("热帖点赞成功：postId={}, userId={}", postId, userId);
    }

    @Override
    public void unlikePost(Long postId, Long userId) {
        // 确保Redis中有点赞数数据（防止升级过程中缓存缺失）
        ensurePostLikeDataInRedis(postId);
        
        // 执行Redis Lua脚本取消点赞（原子性操作）
        Integer result = redisClient.unlikePost(postId, userId);
        
        // 判断操作结果
        AssertUtil.isTrue(result == 1, ResultCode.POST_UNLIKE_ERROR);

        // 发送取消点赞消息到 Kafka
        postKafkaProducer.sendLikeMessage(postId, userId, PostActionEnum.UNLIKE);
        
        // 记录日志
        log.info("热帖取消点赞成功：postId={}, userId={}", postId, userId);
    }

    @Override
    public Long increaseViewCount(Long postId, Long userId) {
        // 确保Redis中有浏览数数据（防止升级过程中缓存缺失）
        ensurePostViewDataInRedis(postId);
        
        // 构建缓存Key
        String viewKey = CacheConstants.getPostViewCountKey(postId);
        // 增加浏览量（从Redis）
        Long viewCount = redisClient.increment(viewKey, CacheConstants.ExpireTime.POST_VIEW_COUNT_EXPIRE);
        // 发送浏览消息到 Kafka
        postKafkaProducer.sendViewMessage(postId, userId);
        // 返回浏览数
        return viewCount;
    }

    /**
     * 从数据库重建帖子详情缓存
     * 
     * @param cacheKey 缓存Key
     * @param postId 帖子ID
     * @param extendedFieldsConverter 扩展字段转换函数
     * @return 帖子详情
     */
    private PostDetailResponse rebuildPostDetailFromDb(String cacheKey, Long postId,
                                                       BiFunction<String, Map<String, String>, Map<String, TemplateFieldInfo>> extendedFieldsConverter) {
        // 从数据库查询
        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        UserEntity user = userDao.getById(post.getUserId());

        // 转换为响应对象（注意：extendedFields 类型不匹配，BeanUtil 会跳过）
        PostDetailResponse detail = BeanUtil.copyProperties(post, PostDetailResponse.class);
        detail.setPostId(postId);
        detail.setUserType(user.getUserType());
        detail.setNickname(user.getNickname());
        detail.setAvatar(user.getAvatar());

        // 转换扩展字段：将 Map<String, String> 转为 Map<String, TemplateFieldInfo>
        if (post.getExtendedFieldMap() != null && !post.getExtendedFieldMap().isEmpty()) {
            detail.setExtendedFields(
                extendedFieldsConverter.apply(post.getPostType(), post.getExtendedFieldMap())
            );
        }
        
        // 存入缓存
        redisClient.set(cacheKey, detail, CacheConstants.ExpireTime.POST_EXPIRE);
        
        log.debug("从数据库重建热帖缓存：postId={}", postId);
        
        return detail;
    }

    /**
     * 检查当前用户是否已点赞
     */
    private Boolean checkIsLiked(Long postId, Long userId) {
        if (userId == null) {
            return false;
        }
        // 检查bitMap是否存在
        String bitmapKey = CacheConstants.getPostLikeBitmapKey(postId);
        Boolean hasKey = redisClient.hasKey(bitmapKey);

        // bitmap 存在
        if (hasKey) {
            // 从Redis Bitmap检查点赞状态
            return redisClient.isInBitMap(bitmapKey, userId);
        }
        // bitmap 不存在：从数据库重建
        boolean existsInDb = postLikeDao.existsByPostIdAndUserId(postId, userId);
        // 异步构建位图
        cacheAsyncHelper.execute(() -> rebuildBitmapByDb(postId));
        // 返回结果
        return existsInDb;
    }

    /**
     * 从数据库重建帖子的喜欢用户位图
     */
    public void rebuildBitmapByDb(Long postId) {
        // 获取帖子的所有点赞用户ID列表
        List<Long> userIdList = postLikeDao.listUserIdsByPostId(postId);
        // 构建缓存Key
        String bitmapKey = CacheConstants.getPostLikeBitmapKey(postId);
        // 批量设置位
        redisClient.setBits(bitmapKey, userIdList, true);
        // 设置过期时间
        redisClient.expire(bitmapKey, CacheConstants.ExpireTime.POST_LIKE_BITMAP_EXPIRE);
    }

    /**
     * 确保Redis中有帖子的点赞数据（防止升级过程中缓存缺失或过期）
     * 使用分布式锁防止并发重建
     * 
     * @param postId 帖子ID
     */
    private void ensurePostLikeDataInRedis(Long postId) {
        // 构建缓存Key
        String likeCountKey = CacheConstants.getPostLikeCountKey(postId);
        
        // 检查点赞数是否存在于Redis
        Boolean hasLikeCount = redisClient.hasKey(likeCountKey);
        
        // 如果不存在，需要从数据库加载
        if (!hasLikeCount) {
            promoteColdPostTask.cachePostLikeCountAndUserBitmap(postId);
        }
    }

    /**
     * 确保Redis中有帖子的浏览数数据（防止升级过程中缓存缺失或过期）
     * 使用分布式锁防止并发重建
     * 
     * @param postId 帖子ID
     */
    private void ensurePostViewDataInRedis(Long postId) {
        // 构建缓存Key
        String viewCountKey = CacheConstants.getPostViewCountKey(postId);
        
        // 检查浏览数是否存在于Redis
        Boolean hasViewCount = redisClient.hasKey(viewCountKey);
        
        // 如果不存在，需要从数据库加载
        if (!hasViewCount) {
            promoteColdPostTask.cachePostViewCount(postId);
        }
    }
}
