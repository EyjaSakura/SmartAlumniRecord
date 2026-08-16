package com.szu.alumni.component.repository.dao.friend;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.friend.request.FriendRequestPageRequest;
import com.szu.alumni.component.common.entity.friend.FriendRequestEntity;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 11:05
 */

public interface FriendRequestDao extends IService<FriendRequestEntity> {

    /**
     * 获取用户收到的好友请求
     * @param userId 用户ID
     * @return 好友请求列表
     */
    Page<FriendRequestEntity> getRequestByReceiverId(FriendRequestPageRequest request, Long userId);

    /**
     * 获取用户发出的好友请求(待处理)
     * @param userId 用户ID
     * @param receiverId 接收方ID
     * @return 好友请求
     */
    FriendRequestEntity getPendingRequest(Long userId, Long receiverId);

    /**
     * 分页获取用户发出的好友请求
     * @param request 分页参数
     * @param userId 发起方用户ID
     * @return 好友请求分页
     */
    Page<FriendRequestEntity> getRequestBySenderId(FriendRequestPageRequest request, Long userId);
}
