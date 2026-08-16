package com.szu.alumni.component.repository.dao.friend.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.friend.request.FriendRequestPageRequest;
import com.szu.alumni.component.common.entity.friend.FriendRequestEntity;
import com.szu.alumni.component.common.enums.FriendRequestStatusEnum;
import com.szu.alumni.component.repository.dao.friend.FriendRequestDao;
import com.szu.alumni.component.repository.mapper.FriendRequestMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 11:05
 */
@Service
public class FriendRequestDaoImpl extends ServiceImpl<FriendRequestMapper, FriendRequestEntity> implements FriendRequestDao {
    /**
     * 获取用户收到的好友请求
     * @param userId 用户ID
     * @return 好友请求列表
     */
    @Override
    public Page<FriendRequestEntity> getRequestByReceiverId(FriendRequestPageRequest request, Long userId) {
        return lambdaQuery()
                .eq(FriendRequestEntity::getReceiverId, userId)
                .orderByDesc(FriendRequestEntity::getCreateTime)
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    /**
     * 获取用户发出的好友请求(待处理)
     *
     * @param userId     用户ID
     * @param receiverId 接收方ID
     * @return 好友请求列表
     */
    @Override
    public FriendRequestEntity getPendingRequest(Long userId, Long receiverId) {
        return lambdaQuery()
                .eq(FriendRequestEntity::getSenderId, userId)
                .eq(FriendRequestEntity::getReceiverId, receiverId)
                .eq(FriendRequestEntity::getRequestStatus, FriendRequestStatusEnum.PENDING.getCode())
                .one();
    }

    @Override
    public Page<FriendRequestEntity> getRequestBySenderId(FriendRequestPageRequest request, Long userId) {
        return lambdaQuery()
                .eq(FriendRequestEntity::getSenderId, userId)
                .orderByDesc(FriendRequestEntity::getCreateTime)
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }
}
