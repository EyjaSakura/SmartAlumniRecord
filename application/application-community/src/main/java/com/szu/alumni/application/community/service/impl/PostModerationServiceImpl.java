package com.szu.alumni.application.community.service.impl;

import com.szu.alumni.application.community.service.PostModerationService;
import com.szu.alumni.application.community.statemachine.PostStateMachineHandler;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.retrofit.client.tencent.TencentCloudClient;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class PostModerationServiceImpl implements PostModerationService {

    @Resource
    private TencentCloudClient tencentCloudClient;

    @Resource
    private PostDao postDao;

    @Resource
    private PostStateMachineHandler postStateMachineHandler;

    @Resource
    private CacheAsyncHelper cacheAsyncHelper;

    /**
     * 异步审核延迟时间（毫秒）
     * 可以根据业务需求调整，避免对数据库造成瞬时压力
     */
    private static final long MODERATION_DELAY_MS = 100;

    @Override
    public void moderatePostAsync(PostEntity postEntity) {
        if (postEntity == null || postEntity.getId() == null) {
            log.warn("帖子实体为空或ID为空，跳过审核");
            return;
        }

        log.info("开始异步审核帖子：帖子ID={}", postEntity.getId());

        // 使用 CacheAsyncHelper 异步执行审核
        cacheAsyncHelper.delayExecute(() -> {
            try {
                // 执行审核
                PostEventEnum event = moderatePost(postEntity);
                
                // 触发状态机事件
                triggerStateMachine(postEntity.getId(), event);
                
            } catch (Exception e) {
                log.error("异步审核帖子失败：帖子ID={}，错误信息：{}", postEntity.getId(), e.getMessage(), e);
                // 审核失败时，触发人工复核事件
                try {
                    triggerStateMachine(postEntity.getId(), PostEventEnum.MANUAL_REVIEW);
                } catch (Exception ex) {
                    log.error("触发人工复核事件失败：帖子ID={}", postEntity.getId(), ex);
                }
            }
        }, MODERATION_DELAY_MS);
    }

    @Override
    public PostEventEnum moderatePost(PostEntity postEntity) {
        if (postEntity == null) {
            log.warn("帖子实体为空，默认返回人工复核事件");
            return PostEventEnum.MANUAL_REVIEW;
        }

        log.info("同步审核帖子：帖子ID={}", postEntity.getId());

        try {
            // 调用腾讯云审核接口
            PostEventEnum event = tencentCloudClient.moderatePost(postEntity);
            
            log.info("帖子审核完成：帖子ID={}，审核结果事件={}", postEntity.getId(), event.getDescription());
            
            return event;
        } catch (Exception e) {
            log.error("调用腾讯云审核接口失败：帖子ID={}，错误信息：{}", postEntity.getId(), e.getMessage(), e);
            // 审核失败时，返回人工复核事件
            return PostEventEnum.MANUAL_REVIEW;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualApprove(Long postId, Long operatorId, String reason) {
        log.info("人工审核通过：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);

        // 查询帖子当前状态
        PostEntity postEntity = postDao.getById(postId);
        if (postEntity == null) {
            log.error("帖子不存在：帖子ID={}", postId);
            throw new BusinessException(ResultCode.POST_NOT_FOUND, "帖子不存在");
        }

        // 触发人工审核通过事件
        boolean success = postStateMachineHandler.handleEventWithState(
                postId, 
                postEntity.getStatus(), 
                PostEventEnum.MANUAL_APPROVE,
                operatorId,
                reason
        );

        if (!success) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "状态转换失败，请检查当前状态是否允许此操作");
        }

        // TODO: 记录操作日志
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualBlock(Long postId, Long operatorId, String reason) {
        log.info("人工审核屏蔽：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);

        // 查询帖子当前状态
        PostEntity postEntity = postDao.getById(postId);
        if (postEntity == null) {
            log.error("帖子不存在：帖子ID={}", postId);
            throw new BusinessException(ResultCode.POST_NOT_FOUND, "帖子不存在");
        }

        // 触发人工审核屏蔽事件
        boolean success = postStateMachineHandler.handleEventWithState(
                postId, 
                postEntity.getStatus(), 
                PostEventEnum.MANUAL_BLOCK,
                operatorId,
                reason
        );

        if (!success) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "状态转换失败，请检查当前状态是否允许此操作");
        }

        // TODO: 记录操作日志
    }

    /**
     * 触发状态机事件
     *
     * @param postId 帖子ID
     * @param event  事件
     */
    private void triggerStateMachine(Long postId, PostEventEnum event) {
        // 1. 查询帖子
        PostEntity postEntity = postDao.getById(postId);
        if (postEntity == null) {
            log.error("帖子不存在：帖子ID={}", postId);
            throw new BusinessException(ResultCode.POST_NOT_FOUND, "帖子不存在");
        }

        PostStatusEnum currentStatus = postEntity.getStatus();

        // 2. 使用状态机处理器处理事件
        boolean success = postStateMachineHandler.handleEventWithState(postId, currentStatus, event);

        if (!success) {
            log.error("状态机事件触发失败：帖子ID={}，当前状态={}，事件={}",
                    postId, currentStatus.getDescription(), event.getDescription());
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "状态转换失败");
        }

        log.info("状态机事件触发成功：帖子ID={}，事件={}", postId, event.getDescription());
    }
}

