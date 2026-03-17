package com.szu.alumni.application.community.service.friend;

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
     * 获取好友申请列表
     * @param request 请求参数
     * @return 好友申请列表
     */
    PageResult<FriendRequestResponse> getFriendRequestList(FriendRequestPageRequest request);

    /**
     * 获取好友列表
     * @return 好友列表
     */
    List<GroupedFriendsResponse> getFriendList();

    /**
     * 发送好友请求
     * @param request 请求参数
     * @return 是否成功
     */
    Boolean sendFriendRequest(CreateFriendRequest request);

    /**
     * 处理好友请求
     * @param request 请求参数
     * @return 是否成功
     */
    Boolean handleFriendRequest(HandleFriendRequest request);

    /**
     * 删除好友
     * @param request 请求参数
     * @return 是否成功
     */
    Boolean deleteFriend(DeleteFriendRequest request);

    /**
     * 判断是否为好友
     */
    Boolean isFriend(Long userId, Long friendId);
}
