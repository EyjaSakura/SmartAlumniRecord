package com.szu.alumni.application.community.service.feedback.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.feedback.FeedbackService;
import com.szu.alumni.component.common.dto.feedback.request.FeedbackPageRequest;
import com.szu.alumni.component.common.dto.feedback.request.SubmitFeedbackRequest;
import com.szu.alumni.component.common.dto.feedback.response.FeedbackResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.feedback.FeedbackEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.feedback.FeedbackDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户反馈服务实现类
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackDao feedbackDao;
    private final UserDao userDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitFeedback(SubmitFeedbackRequest request) {
        // 获取当前用户 ID（允许匿名用户，此时 userId 为 null）
        Long userId = UserContextHolder.getUserId();

        // 验证反馈内容
        AssertUtil.notBlank(request.getContent(), "反馈内容不能为空");

        // 构建反馈实体
        FeedbackEntity feedback = FeedbackEntity.builder()
                .userId(userId)
                .contact(request.getContact())
                .type(request.getType())
                .content(request.getContent())
                .images(request.getImages())
                .status(0) // 默认为未读
                .star(0)   // 默认为非星标
                .build();

        // 保存反馈
        boolean success = feedbackDao.save(feedback);
        AssertUtil.isTrue(success, "保存反馈失败");

        log.info("用户反馈提交成功：feedbackId={}, userId={}, type={}",
                feedback.getId(), userId, request.getType());

        return feedback.getId();
    }

    @Override
    public PageResult<FeedbackResponse> getMyFeedbackList(FeedbackPageRequest request) {
        // 获取当前用户 ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, "用户未登录");

        // 设置查询用户 ID
        request.setUserId(userId);

        // 分页查询
        Page<FeedbackEntity> page = new Page<>(request.getCurrent(), request.getSize());
        Page<FeedbackEntity> resultPage = feedbackDao.selectFeedbackPage(page, request);

        if (CollUtil.isEmpty(resultPage.getRecords())) {
            return new PageResult<>(Collections.emptyList(), 0L,
                    (long) request.getCurrent(), (long) request.getSize());
        }

        // 转换为响应对象
        List<FeedbackResponse> responseList = resultPage.getRecords().stream()
                .map(feedbackEntity -> convertToResponse(feedbackEntity,false))
                .collect(Collectors.toList());

        return new PageResult<>(responseList, resultPage.getTotal(),
                resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    public PageResult<FeedbackResponse> getAllFeedbackList(FeedbackPageRequest request) {
        // 分页查询
        Page<FeedbackEntity> page = new Page<>(request.getCurrent(), request.getSize());
        Page<FeedbackEntity> resultPage = feedbackDao.selectFeedbackPage(page, request);

        if (CollUtil.isEmpty(resultPage.getRecords())) {
            return new PageResult<>(Collections.emptyList(), 0L,
                    (long) request.getCurrent(), (long) request.getSize());
        }

        // 转换为响应对象
        List<FeedbackResponse> responseList = resultPage.getRecords().stream()
                .map(feedbackEntity -> convertToResponse(feedbackEntity,true))
                .collect(Collectors.toList());

        return new PageResult<>(responseList, resultPage.getTotal(),
                resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFeedbackStatus(Long feedbackId, Integer status) {
        // 查询反馈
        FeedbackEntity feedback = feedbackDao.getById(feedbackId);
        AssertUtil.notNull(feedback, "反馈不存在");

        // 更新状态
        boolean success = feedbackDao.updateStatus(feedbackId, status);
        AssertUtil.isTrue(success, "更新反馈状态失败");

        log.info("反馈状态更新成功：feedbackId={}, status={}", feedbackId, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFeedbackStar(Long feedbackId, Integer star) {
        // 查询反馈
        FeedbackEntity feedback = feedbackDao.getById(feedbackId);
        AssertUtil.notNull(feedback, "反馈不存在");

        // 更新星标
        boolean success = feedbackDao.updateStar(feedbackId, star);
        AssertUtil.isTrue(success, "更新星标状态失败");

        log.info("反馈星标更新成功：feedbackId={}, star={}", feedbackId, star);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyFeedback(Long feedbackId, String replyContent) {
        // 查询反馈
        FeedbackEntity feedback = feedbackDao.getById(feedbackId);
        AssertUtil.notNull(feedback, "反馈不存在");

        // 更新回复内容
        boolean success = feedbackDao.updateReply(feedbackId, replyContent);
        AssertUtil.isTrue(success, "更新回复内容失败");

        // 同时将状态改为已处理
        feedbackDao.updateStatus(feedbackId, 2);

        log.info("反馈回复成功：feedbackId={}, replyLength={}",
                feedbackId, replyContent != null ? replyContent.length() : 0);
    }

    /**
     * 将反馈实体转换为响应对象
     * @param feedback 反馈实体
     * @return 反馈响应对象
     */
    private FeedbackResponse convertToResponse(FeedbackEntity feedback,boolean isAdmin) {
        FeedbackResponse.FeedbackResponseBuilder builder = FeedbackResponse.builder()
                .id(feedback.getId())
                .userId(feedback.getUserId())
                .contact(feedback.getContact())
                .type(feedback.getType())
                .content(feedback.getContent())
                .images(feedback.getImages())
                .status(isAdmin? feedback.getStatus() : null)
                .star(isAdmin?feedback.getStar(): null)
                .reply(feedback.getReply())
                .createTime(feedback.getCreateTime())
                .updateTime(feedback.getUpdateTime());

        // 如果有用户 ID，查询用户信息
        if (feedback.getUserId() != null) {
            UserEntity user = userDao.getById(feedback.getUserId());
            if (user != null) {
                builder.username(user.getUsername())
                        .nickname(user.getNickname())
                        .avatar(user.getAvatar());
            }
        }

        return builder.build();
    }
}
