package com.szu.alumni.application.community.controller.friend;

import com.szu.alumni.application.community.service.friend.FriendService;
import com.szu.alumni.component.common.dto.friend.request.CreateFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.DeleteFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.FriendRequestPageRequest;
import com.szu.alumni.component.common.dto.friend.request.HandleFriendRequest;
import com.szu.alumni.component.common.dto.friend.response.FriendRequestResponse;
import com.szu.alumni.component.common.dto.friend.response.GroupedFriendsResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 11:06
 */
@Slf4j
@RestController
@RequestMapping("/community/friend")
@RequiredArgsConstructor
@Tag(name = "好友相关控制器", description = "好友相关接口")
public class FriendController {

    private final FriendService friendService;

    /**
     * 发送好友请求
     * @param request 请求参数
     */
    @PostMapping("/send-request")
    private Result<Boolean> sendFriendRequest(@RequestBody CreateFriendRequest  request) {
        return Result.success(friendService.sendFriendRequest(request));
    }

    /**
     * 处理好友请求
     */
    @PostMapping("/handle-request")
    private Result<Boolean> handleFriendRequest(@RequestBody HandleFriendRequest request) {
        return Result.success(friendService.handleFriendRequest(request));
    }

    /**
     * 删除好友
     */
    @DeleteMapping
    private Result<Boolean> deleteFriend(@RequestBody DeleteFriendRequest request) {
        return Result.success(friendService.deleteFriend(request));
    }

    /**
     * 获取好友列表
     */
    @GetMapping("/list")
    private Result<List<GroupedFriendsResponse>> getFriendList() {
        return Result.success(friendService.getFriendList());
    }

    /**
     * 获取好友申请列表 分页
     */
    @PostMapping("/request-list")
    private Result<PageResult<FriendRequestResponse>> getFriendRequestList(@RequestBody FriendRequestPageRequest request) {
        return Result.success(friendService.getFriendRequestList(request));
    }


}
