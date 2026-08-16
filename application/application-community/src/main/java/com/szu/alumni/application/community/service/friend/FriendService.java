package com.szu.alumni.application.community.service.friend;

import com.szu.alumni.component.common.dto.friend.request.CancelFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.CreateFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.DeleteFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.FriendRequestPageRequest;
import com.szu.alumni.component.common.dto.friend.request.HandleFriendRequest;
import com.szu.alumni.component.common.dto.friend.response.FriendRequestResponse;
import com.szu.alumni.component.common.dto.friend.response.GroupedFriendsResponse;
import com.szu.alumni.component.common.dto.page.PageResult;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 11:07
 */
public interface FriendService {
    /**
     * 获取收到的好友申请列表
     */
    PageResult<FriendRequestResponse> getFriendRequestList(FriendRequestPageRequest request);

    /**
     * 获取发出的好友申请列表
     */
    PageResult<FriendRequestResponse> getSentFriendRequestList(FriendRequestPageRequest request);

    /**
     * 获取好友列表
     */
    List<GroupedFriendsResponse> getFriendList();

    /**
     * 发送好友请求（预扣发起方积分）
     */
    Boolean sendFriendRequest(CreateFriendRequest request);

    /**
     * 处理好友请求（同意奖励接收方 / 拒绝退回发起方）
     */
    Boolean handleFriendRequest(HandleFriendRequest request);

    /**
     * 发起方撤销 PENDING 申请并退回积分
     */
    Boolean cancelFriendRequest(CancelFriendRequest request);

    /**
     * 删除好友
     */
    Boolean deleteFriend(DeleteFriendRequest request);

    /**
     * 判断是否为好友
     */
    Boolean isFriend(Long userId, Long friendId);
}
