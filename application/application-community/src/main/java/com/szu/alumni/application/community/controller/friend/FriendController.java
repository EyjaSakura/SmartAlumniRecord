package com.szu.alumni.application.community.controller.friend;

import com.szu.alumni.application.community.service.friend.FriendService;
import com.szu.alumni.component.common.dto.friend.request.CancelFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.CreateFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.DeleteFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.FriendRequestPageRequest;
import com.szu.alumni.component.common.dto.friend.request.HandleFriendRequest;
import com.szu.alumni.component.common.dto.friend.response.FriendRequestResponse;
import com.szu.alumni.component.common.dto.friend.response.GroupedFriendsResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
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
     */
    @PostMapping("/send-request")
    @Operation(summary = "发送好友请求", description = "发送成功时预扣发起方积分，余额不足则失败")
    public Result<Boolean> sendFriendRequest(@RequestBody CreateFriendRequest request) {
        return Result.success(friendService.sendFriendRequest(request));
    }

    /**
     * 处理好友请求
     */
    @PostMapping("/handle-request")
    @Operation(summary = "处理好友请求", description = "同意：接收方加分；拒绝：发起方退回预扣积分")
    public Result<Boolean> handleFriendRequest(@RequestBody HandleFriendRequest request) {
        return Result.success(friendService.handleFriendRequest(request));
    }

    /**
     * 发起方撤销好友申请
     */
    @PostMapping("/cancel-request")
    @Operation(summary = "撤销好友申请", description = "仅发起方且状态为PENDING时可撤销，并退回预扣积分")
    public Result<Boolean> cancelFriendRequest(@RequestBody CancelFriendRequest request) {
        return Result.success(friendService.cancelFriendRequest(request));
    }

    /**
     * 删除好友
     */
    @DeleteMapping
    @Operation(summary = "删除好友")
    public Result<Boolean> deleteFriend(@RequestBody DeleteFriendRequest request) {
        return Result.success(friendService.deleteFriend(request));
    }

    /**
     * 获取好友列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取好友列表")
    public Result<List<GroupedFriendsResponse>> getFriendList() {
        return Result.success(friendService.getFriendList());
    }

    /**
     * 获取收到的好友申请列表
     */
    @PostMapping("/request-list")
    @Operation(summary = "获取收到的好友申请列表")
    public Result<PageResult<FriendRequestResponse>> getFriendRequestList(@RequestBody FriendRequestPageRequest request) {
        return Result.success(friendService.getFriendRequestList(request));
    }

    /**
     * 获取发出的好友申请列表
     */
    @PostMapping("/sent-request-list")
    @Operation(summary = "获取发出的好友申请列表", description = "用于发起方查看申请并撤销")
    public Result<PageResult<FriendRequestResponse>> getSentFriendRequestList(@RequestBody FriendRequestPageRequest request) {
        return Result.success(friendService.getSentFriendRequestList(request));
    }
}
