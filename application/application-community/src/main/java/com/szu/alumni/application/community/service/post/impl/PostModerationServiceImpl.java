package com.szu.alumni.application.community.service.post.impl;

import com.szu.alumni.application.community.service.post.PostModerationService;
import com.szu.alumni.application.community.statemachine.PostStateMachineHandler;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.post.PostReviewEntity;
import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostReviewDao;
import com.szu.alumni.component.retrofit.client.tencent.TencentCloudClient;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 帖子审核服务实现
 * <p>
 * 核心流程：
 * 1. 帖子发布时，状态设置为 REVIEWING（审核中）
 * 2. 异步调用腾讯云审核接口
 * 3. 根据审核结果触发状态机事件
 * 4. 状态机更新帖子状态
 * 5. 触发监听器执行后续业务逻辑
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostModerationServiceImpl implements PostModerationService {

    private final PostDao postDao;
    private final PostReviewDao postReviewDao;
    private final CacheAsyncHelper cacheAsyncHelper;
    private final TencentCloudClient tencentCloudClient;
    private final PostStateMachineHandler postStateMachineHandler;


    @Override
    public void moderatePostAsync(PostEntity postEntity) {
        if (postEntity == null || postEntity.getId() == null) {
            log.warn("帖子实体为空或ID为空，跳过审核");
            return;
        }

        log.info("开始异步审核帖子：帖子ID={}", postEntity.getId());

        // 使用 CacheAsyncHelper 异步执行审核
        cacheAsyncHelper.execute(() -> {
            // 调用腾讯云审核接口
            PostEventEnum event = tencentCloudClient.moderatePost(postEntity);
            // 触发状态机事件
            triggerStateMachine(postEntity.getId(), event, 0L, "机器审核结果：" + event.getDescription());
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualApprove(Long postId, Long operatorId, String reason) {
        log.info("人工审核通过：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);

        // 触发状态机事件
        triggerStateMachine(postId, PostEventEnum.MANUAL_APPROVE, operatorId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualBlock(Long postId, Long operatorId, String reason) {
        log.info("人工审核屏蔽：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);

        // 触发状态机事件
        triggerStateMachine(postId, PostEventEnum.MANUAL_BLOCK, operatorId, reason);
    }


    @Override
    public List<PostReviewEntity> getReviewOpinions(Long postId) {
        log.info("查询帖子审核意见：postId={}", postId);

        // 校验帖子是否存在
        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);

        // 查询审核记录列表（按时间升序）
        List<PostReviewEntity> reviews =
                postReviewDao.listByPostId(postId);

        log.info("查询帖子审核意见完成：postId={}, 审核记录数={}", postId, reviews.size());

        return reviews;
    }

    /**
     * 触发状态机事件
     *
     * @param postId 帖子ID
     * @param event  事件
     */
    private void triggerStateMachine(Long postId, PostEventEnum event, Long operatorId, String reason) {
        // 1. 查询帖子
        PostEntity postEntity = postDao.getById(postId);
        AssertUtil.notNull(postEntity, ResultCode.POST_NOT_FOUND);
        PostStatusEnum currentStatus = postEntity.getStatus();

        // 2. 人工操作状态预校验
        preCheck(currentStatus, event);

        // 3. 使用状态机处理器处理事件
        boolean success = postStateMachineHandler.handleEventWithState(postId, currentStatus, event, operatorId, reason);
        String format = String.format("状态机事件触发失败：帖子ID=%s，当前状态=%s，事件=%s", postId, currentStatus.getDescription(), event.getDescription());
        AssertUtil.isTrue(success, ResultCode.POST_STATE_MACHINE_ERROR, format);

        log.info("状态机事件触发成功：帖子ID={}，事件={}", postId, event.getDescription());
    }

    /**
     * 人工操作状态预校验
     */
    private void preCheck( PostStatusEnum currentStatus, PostEventEnum event) {
//        AssertUtil.isFalse(currentStatus != PostStatusEnum.REVIEWING &&
//                        (event == PostEventEnum.MANUAL_APPROVE || event == PostEventEnum.MANUAL_BLOCK),
//                ResultCode.POST_STATUS_ERROR, "帖子非待审核状态，请勿操作！");
    }
}

