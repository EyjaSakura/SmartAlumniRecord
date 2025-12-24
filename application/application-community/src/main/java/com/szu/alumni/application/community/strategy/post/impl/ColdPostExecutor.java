package com.szu.alumni.application.community.strategy.post.impl;

import cn.hutool.core.bean.BeanUtil;
import com.szu.alumni.application.community.strategy.post.PostExecutor;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;
import com.szu.alumni.component.common.enums.PostHeadEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 冷帖执行器
 * 冷帖直接操作数据库，不使用Redis缓存
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ColdPostExecutor implements PostExecutor {

    private final PostDao postDao;
    private final PostLikeDao postLikeDao;

    @Override
    public PostHeadEnum getPostHead() {
        return PostHeadEnum.COLD_POST;
    }

    @Override
    public PostDetailResponse getPostDetail(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        // 直接从数据库查询帖子详情
        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);

        // 转换为响应对象
        PostDetailResponse detail = BeanUtil.copyProperties(post, PostDetailResponse.class);
        detail.setPostId(postId);

        // 判断是否已点赞（直接查数据库）
        Boolean isLiked = false;
        if (userId != null) {
            isLiked = postLikeDao.existsByPostIdAndUserId(postId, userId);
        }
        detail.setIsLiked(isLiked);

        log.debug("冷帖详情查询成功（直接从数据库）：postId={}", postId);

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likePost(Long postId, Long userId) {
        // 判断是否已点赞
        boolean liked = postLikeDao.existsByPostIdAndUserId(postId, userId);
        AssertUtil.isFalse(liked, ResultCode.POST_ALREADY_LIKED);

        // 创建点赞记录
        PostLikeEntity likeEntity = PostLikeEntity.builder()
                .postId(postId)
                .userId(userId)
                .createTime(LocalDateTime.now())
                .build();

        // 保存点赞记录
        boolean saved = postLikeDao.save(likeEntity);
        AssertUtil.isTrue(saved, ResultCode.POST_LIKE_ERROR);

        // 增加帖子点赞数（直接操作数据库）
        postDao.increaseLikeCountDirectly(postId);

        log.info("冷帖点赞成功（直接操作数据库）：postId={}, userId={}", postId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikePost(Long postId, Long userId) {
        // 判断是否已点赞
        boolean liked = postLikeDao.existsByPostIdAndUserId(postId, userId);
        AssertUtil.isTrue(liked, ResultCode.POST_NOT_LIKED);

        // 删除点赞记录
        boolean deleted = postLikeDao.deleteByPostIdAndUserId(postId, userId);
        AssertUtil.isTrue(deleted, ResultCode.POST_UNLIKE_ERROR);

        // 减少帖子点赞数（直接操作数据库）
        postDao.decreaseLikeCountDirectly(postId);

        log.info("冷帖取消点赞成功（直接操作数据库）：postId={}, userId={}", postId, userId);
    }

    @Override
    public void increaseViewCount(Long postId) {
        // 直接操作数据库增加浏览量
        postDao.increaseViewCountDirectly(postId);

        log.debug("冷帖浏览量+1（直接操作数据库）：postId={}", postId);
    }
}
