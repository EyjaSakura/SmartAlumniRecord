package com.szu.alumni.application.community.service.post.impl;

import com.szu.alumni.application.community.service.post.PostHotColdJudgeService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostHeadEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 帖子冷热判断服务实现类
 * 根据点赞数、评论数、浏览量等指标判断帖子冷热
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostHotColdJudgeServiceImpl implements PostHotColdJudgeService {

    private final RedisClient redisClient;

    /**
     * 热帖判定条件（可以后期调整为配置化）
     */
    private static final class HotPostThreshold {
        /**
         * 最低点赞数
         */
        static final int MIN_LIKE_COUNT = 50;

        /**
         * 最低评论数
         */
        static final int MIN_COMMENT_COUNT = 10;

        /**
         * 最低浏览量
         */
        static final long MIN_VIEW_COUNT = 500L;

        /**
         * 热度分数阈值（综合权重：点赞*2 + 评论*3 + 浏览*0.1）
         */
        static final double MIN_HOT_SCORE = 200.0;
    }

    @Override
    public PostHeadEnum judgePostHeat(PostEntity post) {
        // 判断帖子是否满足热帖条件
        return isHotPost(post) ? PostHeadEnum.HOT_POST : PostHeadEnum.COLD_POST;
    }

    @Override
    public boolean isHotPost(PostEntity post) {
        if (post == null) {
            return false;
        }

        // 获取帖子的各项指标
        int likeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
        int commentCount = post.getCommentCount() != null ? post.getCommentCount() : 0;
        long viewCount = post.getViewCount() != null ? post.getViewCount() : 0L;

        // 计算热度分数
        double hotScore = calculateHotScore(likeCount, commentCount, viewCount);

        // 判断是否达到热帖标准（多维度判断）
        boolean reachMinThreshold = likeCount >= HotPostThreshold.MIN_LIKE_COUNT
                || commentCount >= HotPostThreshold.MIN_COMMENT_COUNT
                || viewCount >= HotPostThreshold.MIN_VIEW_COUNT;

        boolean reachHotScore = hotScore >= HotPostThreshold.MIN_HOT_SCORE;

        // 记录日志
        log.debug("帖子热度判断: postId={}, likeCount={}, commentCount={}, viewCount={}, hotScore={}, isHot={}", 
                post.getId(), likeCount, commentCount, viewCount, hotScore, reachMinThreshold && reachHotScore);

        return reachMinThreshold && reachHotScore;
    }

    @Override
    public void markAsHotPost(Long postId) {
        // 将帖子ID存入Redis Bitmap（offset为postId）
        String bitmapKey = CacheConstants.getHotPostBitmapKey();
        redisClient.setBit(bitmapKey, postId, true);
        
        // 记录日志
        log.info("帖子已标记为热帖: postId={}", postId);
    }

    @Override
    public void markAsColdPost(Long postId) {
        // 从Redis Bitmap中移除（设置为0）
        String bitmapKey = CacheConstants.getHotPostBitmapKey();
        redisClient.setBit(bitmapKey, postId, false);
        
        // 记录日志
        log.info("帖子已标记为冷帖: postId={}", postId);
    }

    @Override
    public boolean isMarkedAsHotPost(Long postId) {
        // 从Redis Bitmap中查询
        String bitmapKey = CacheConstants.getHotPostBitmapKey();
        Boolean isHot = redisClient.getBit(bitmapKey, postId);
        return Boolean.TRUE.equals(isHot);
    }

    /**
     * 计算帖子热度分数
     * 公式：点赞数*2 + 评论数*3 + 浏览量*0.1
     * 
     * @param likeCount 点赞数
     * @param commentCount 评论数
     * @param viewCount 浏览量
     * @return 热度分数
     */
    private double calculateHotScore(int likeCount, int commentCount, long viewCount) {
        return likeCount * 2.0 + commentCount * 3.0 + viewCount * 0.1;
    }
}

