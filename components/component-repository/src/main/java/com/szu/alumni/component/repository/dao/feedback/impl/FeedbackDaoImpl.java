package com.szu.alumni.component.repository.dao.feedback.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.feedback.request.FeedbackPageRequest;
import com.szu.alumni.component.common.entity.feedback.FeedbackEntity;
import com.szu.alumni.component.repository.dao.feedback.FeedbackDao;
import com.szu.alumni.component.repository.mapper.FeedbackMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户反馈 DAO 实现类
 * 使用 MyBatis-Plus 在 DAO 层实现业务逻辑
 *
 * @author SmartAlumniRecord
 */
@Service
public class FeedbackDaoImpl extends ServiceImpl<FeedbackMapper, FeedbackEntity> implements FeedbackDao {

    @Override
    public Page<FeedbackEntity> selectFeedbackPage(Page<FeedbackEntity> page, FeedbackPageRequest request) {
        LambdaQueryWrapper<FeedbackEntity> queryWrapper = new LambdaQueryWrapper<>();

        // 按用户 ID 筛选（可选）
        if (request.getUserId() != null) {
            queryWrapper.eq(FeedbackEntity::getUserId, request.getUserId());
        }

        // 按类型筛选（可选）
        if (request.getType() != null) {
            queryWrapper.eq(FeedbackEntity::getType, request.getType());
        }

        // 按状态筛选（可选）
        if (request.getStatus() != null) {
            queryWrapper.eq(FeedbackEntity::getStatus, request.getStatus());
        }

        // 按星标筛选（可选）
        if (request.getStar() != null) {
            queryWrapper.eq(FeedbackEntity::getStar, request.getStar());
        }

        // 默认按创建时间倒序
        queryWrapper.orderByDesc(FeedbackEntity::getCreateTime);

        return page(page, queryWrapper);
    }

    @Override
    public List<FeedbackEntity> listByUserId(Long userId) {
        return lambdaQuery()
                .eq(FeedbackEntity::getUserId, userId)
                .orderByDesc(FeedbackEntity::getCreateTime)
                .list();
    }

    @Override
    public FeedbackEntity getByIdAndUserId(Long feedbackId, Long userId) {
        return lambdaQuery()
                .eq(FeedbackEntity::getId, feedbackId)
                .eq(FeedbackEntity::getUserId, userId)
                .one();
    }

    @Override
    public Long countByUserId(Long userId) {
        return lambdaQuery()
                .eq(FeedbackEntity::getUserId, userId)
                .count();
    }

    @Override
    public Long countUnread() {
        return lambdaQuery()
                .eq(FeedbackEntity::getStatus, 0)
                .count();
    }

    @Override
    public Long countProcessed() {
        return lambdaQuery()
                .eq(FeedbackEntity::getStatus, 2)
                .count();
    }

    @Override
    public boolean updateStatus(Long feedbackId, Integer status) {
        return baseMapper.updateStatus(feedbackId, status) > 0;
    }

    @Override
    public boolean updateStar(Long feedbackId, Integer star) {
        return baseMapper.updateStar(feedbackId, star) > 0;
    }

    @Override
    public boolean updateReply(Long feedbackId, String reply) {
        return baseMapper.updateReply(feedbackId, reply) > 0;
    }
}
