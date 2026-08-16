package com.szu.alumni.application.community.service.friend.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.friend.FriendService;
import com.szu.alumni.component.auth.service.score.ScoreRuntimeService;
import com.szu.alumni.component.common.dto.friend.request.CancelFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.CreateFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.DeleteFriendRequest;
import com.szu.alumni.component.common.dto.friend.request.FriendRequestPageRequest;
import com.szu.alumni.component.common.dto.friend.request.HandleFriendRequest;
import com.szu.alumni.component.common.dto.friend.response.FriendRequestResponse;
import com.szu.alumni.component.common.dto.friend.response.FriendResponse;
import com.szu.alumni.component.common.dto.friend.response.GroupedFriendsResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.friend.FriendRequestEntity;
import com.szu.alumni.component.common.entity.friend.FriendshipEntity;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.FriendRequestStatusEnum;
import com.szu.alumni.component.repository.dao.friend.FriendRequestDao;
import com.szu.alumni.component.repository.dao.friend.FriendshipDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 11:08
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {

    /** 发送申请时发起方预扣 */
    private static final String FRIEND_ADD_COST_ACTION_CODE = "friend_add_cost";
    /** 同意时接收方奖励 */
    private static final String FRIEND_ADD_REWARD_ACTION_CODE = "friend_add_reward";
    /** 拒绝/撤销时发起方退回 */
    private static final String FRIEND_ADD_REFUND_ACTION_CODE = "friend_add_refund";

    private final FriendshipDao friendshipDao;
    private final FriendRequestDao friendRequestDao;
    private final UserDao userDao;
    private final ScoreRuntimeService scoreRuntimeService;

    @Override
    public PageResult<FriendRequestResponse> getFriendRequestList(FriendRequestPageRequest request) {
        Long userId = UserContextHolder.getUserId();
        Page<FriendRequestEntity> requests = friendRequestDao.getRequestByReceiverId(request, userId);

        Set<Long> senderIds = requests.getRecords().stream()
                .map(FriendRequestEntity::getSenderId)
                .collect(Collectors.toSet());
        Map<Long, UserEntity> senderMap = getUserMap(senderIds);

        List<FriendRequestResponse> responses = requests.getRecords().stream().map(one -> {
            UserEntity sender = senderMap.get(one.getSenderId());
            return FriendRequestResponse.builder()
                    .id(one.getId())
                    .senderId(one.getSenderId())
                    .senderRealName(one.getSenderRealName())
                    .senderAvatar(sender != null ? sender.getAvatar() : null)
                    .receiverId(one.getReceiverId())
                    .message(one.getMessage())
                    .requestStatus(one.getRequestStatus())
                    .createTime(one.getCreateTime())
                    .build();
        }).toList();
        return new PageResult<>(responses, requests.getTotal(), requests.getCurrent(), requests.getSize());
    }

    @Override
    public PageResult<FriendRequestResponse> getSentFriendRequestList(FriendRequestPageRequest request) {
        Long userId = UserContextHolder.getUserId();
        Page<FriendRequestEntity> requests = friendRequestDao.getRequestBySenderId(request, userId);

        Set<Long> receiverIds = requests.getRecords().stream()
                .map(FriendRequestEntity::getReceiverId)
                .collect(Collectors.toSet());
        Map<Long, UserEntity> receiverMap = getUserMap(receiverIds);

        List<FriendRequestResponse> responses = requests.getRecords().stream().map(one -> {
            UserEntity receiver = receiverMap.get(one.getReceiverId());
            return FriendRequestResponse.builder()
                    .id(one.getId())
                    .senderId(one.getSenderId())
                    .senderRealName(one.getSenderRealName())
                    .receiverId(one.getReceiverId())
                    .receiverRealName(receiver != null ? receiver.getRealName() : null)
                    .receiverAvatar(receiver != null ? receiver.getAvatar() : null)
                    .message(one.getMessage())
                    .requestStatus(one.getRequestStatus())
                    .createTime(one.getCreateTime())
                    .build();
        }).toList();
        return new PageResult<>(responses, requests.getTotal(), requests.getCurrent(), requests.getSize());
    }

    @Override
    public List<GroupedFriendsResponse> getFriendList() {
        Long userId = UserContextHolder.getUserId();
        List<FriendshipEntity> friendList = friendshipDao.getFriendList(userId);

        if (friendList.isEmpty()) {
            return List.of();
        }

        Set<Long> friendIds = friendList.stream()
                .map(FriendshipEntity::getFriendId)
                .collect(Collectors.toSet());
        Map<Long, UserEntity> friendMap = getUserMap(friendIds);

        List<FriendResponse> friendResponses = friendList.stream()
                .map(friendship -> {
                    UserEntity user = friendMap.get(friendship.getFriendId());
                    return FriendResponse.builder()
                            .userId(friendship.getFriendId())
                            .realName(user != null ? user.getRealName() : null)
                            .avatar(user != null ? user.getAvatar() : null)
                            .build();
                })
                .toList();
        return groupFriendsByFirstLetter(friendResponses);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean sendFriendRequest(CreateFriendRequest request) {
        Long userId = UserContextHolder.getUserId();

        UserEntity receiver = userDao.getById(request.getReceiverId());
        AssertUtil.isTrue(receiver != null, ResultCode.USER_NOT_FOUND);
        FriendshipEntity ship = friendshipDao.getShip(userId, request.getReceiverId());
        AssertUtil.isNull(ship, ResultCode.FRIENDSHIP_EXIST);

        // 已有 PENDING：不重复扣分，直接成功
        FriendRequestEntity pending = friendRequestDao.getPendingRequest(userId, request.getReceiverId());
        if (pending != null) {
            return true;
        }

        ScoreRuleEntity costRule = scoreRuntimeService.getEnabledRule(FRIEND_ADD_COST_ACTION_CODE);
        AssertUtil.notNull(costRule, "未配置启用的加好友预扣规则");
        AssertUtil.isTrue(costRule.getScore() != null && costRule.getScore() < 0, "加好友预扣规则分值必须为负数");
        // 余额不足则拒发（错误返回给发起方）
        scoreRuntimeService.checkDeductAvailableScore(userId, costRule.getScore());

        UserEntity sender = userDao.getById(userId);
        FriendRequestEntity friendRequest = FriendRequestEntity.builder()
                .senderId(userId)
                .senderRealName(sender.getRealName())
                .receiverId(request.getReceiverId())
                .message(request.getMessage())
                .requestStatus(FriendRequestStatusEnum.PENDING.getCode())
                .build();
        AssertUtil.isTrue(friendRequestDao.save(friendRequest), ResultCode.BUSINESS_ERROR);

        Long relationId = friendRequest.getId() == null ? 0L : friendRequest.getId();
        scoreRuntimeService.applyScoreChange(userId, costRule, relationId, "发送好友申请预扣积分");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean handleFriendRequest(HandleFriendRequest request) {
        Long userId = UserContextHolder.getUserId();

        FriendRequestEntity requestEntity = friendRequestDao.getById(request.getRequestId());
        AssertUtil.notNull(requestEntity, ResultCode.FRIEND_REQUEST_NOT_FOUND);
        AssertUtil.isTrue(requestEntity.getReceiverId().equals(userId), ResultCode.FRIEND_REQUEST_NOT_YOURS);
        AssertUtil.isTrue(requestEntity.getRequestStatus().equals(FriendRequestStatusEnum.PENDING.getCode()),
                ResultCode.FRIEND_REQUEST_STATUS_ERROR);

        boolean accepted = FriendRequestStatusEnum.ACCEPTED.getCode().equals(request.getRequestStatus());
        boolean rejected = FriendRequestStatusEnum.REJECTED.getCode().equals(request.getRequestStatus());
        AssertUtil.isTrue(accepted || rejected, ResultCode.FRIEND_REQUEST_STATUS_ERROR);

        Long senderId = requestEntity.getSenderId();
        Long relationId = requestEntity.getId() == null ? 0L : requestEntity.getId();

        // 先改状态，保证同一 PENDING 只会出口一次
        requestEntity.setRequestStatus(request.getRequestStatus());
        AssertUtil.isTrue(friendRequestDao.updateById(requestEntity), ResultCode.BUSINESS_ERROR);

        if (rejected) {
            refundFriendAddCost(senderId, relationId, "好友申请被拒绝，退回预扣积分");
            return true;
        }

        // 同意：已是好友则退回预扣（避免积分悬挂），不重复建关系/发奖励
        FriendshipEntity existShip = friendshipDao.getShip(userId, senderId);
        if (existShip != null) {
            refundFriendAddCost(senderId, relationId, "已是好友，退回申请预扣积分");
            return true;
        }

        FriendshipEntity friendship1 = FriendshipEntity.builder()
                .userId(userId)
                .friendId(senderId)
                .build();
        FriendshipEntity friendship2 = FriendshipEntity.builder()
                .userId(senderId)
                .friendId(userId)
                .build();
        AssertUtil.isTrue(friendshipDao.save(friendship1) && friendshipDao.save(friendship2), ResultCode.BUSINESS_ERROR);

        ScoreRuleEntity rewardRule = scoreRuntimeService.getEnabledRule(FRIEND_ADD_REWARD_ACTION_CODE);
        AssertUtil.notNull(rewardRule, "未配置启用的加好友奖励规则");
        AssertUtil.isTrue(rewardRule.getScore() != null && rewardRule.getScore() > 0, "加好友奖励规则分值必须为正数");
        scoreRuntimeService.applyScoreChange(userId, rewardRule, relationId, "同意好友申请奖励积分");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean cancelFriendRequest(CancelFriendRequest request) {
        Long userId = UserContextHolder.getUserId();

        FriendRequestEntity requestEntity = friendRequestDao.getById(request.getRequestId());
        AssertUtil.notNull(requestEntity, ResultCode.FRIEND_REQUEST_NOT_FOUND);
        // 仅发起方可撤
        AssertUtil.isTrue(requestEntity.getSenderId().equals(userId), ResultCode.FRIEND_REQUEST_NOT_YOURS);
        // 仅 B 未处理（PENDING）时可撤
        AssertUtil.isTrue(requestEntity.getRequestStatus().equals(FriendRequestStatusEnum.PENDING.getCode()),
                ResultCode.FRIEND_REQUEST_STATUS_ERROR);

        requestEntity.setRequestStatus(FriendRequestStatusEnum.CANCELLED.getCode());
        AssertUtil.isTrue(friendRequestDao.updateById(requestEntity), ResultCode.BUSINESS_ERROR);

        Long relationId = requestEntity.getId() == null ? 0L : requestEntity.getId();
        refundFriendAddCost(userId, relationId, "发起方撤销好友申请，退回预扣积分");
        return true;
    }

    @Override
    public Boolean deleteFriend(DeleteFriendRequest request) {
        Long userId = UserContextHolder.getUserId();

        FriendshipEntity ship = friendshipDao.getShip(userId, request.getFriendId());
        FriendshipEntity ship1 = friendshipDao.getShip(request.getFriendId(), userId);
        AssertUtil.isTrue(ship != null && ship1 != null, ResultCode.FRIENDSHIP_NOT_FOUND);
        List<Long> idsToDelete = Arrays.asList(ship.getId(), ship1.getId());

        boolean delete = friendshipDao.removeBatchByIds(idsToDelete);
        AssertUtil.isTrue(delete, ResultCode.BUSINESS_ERROR);
        return true;
    }

    @Override
    public Boolean isFriend(Long userId, Long friendId) {
        FriendshipEntity ship = friendshipDao.getShip(userId, friendId);
        return ship != null;
    }

    /**
     * 退回发送申请时的预扣积分（拒绝 / 撤销）
     */
    private void refundFriendAddCost(Long senderUserId, Long relationId, String remark) {
        ScoreRuleEntity refundRule = scoreRuntimeService.getEnabledRule(FRIEND_ADD_REFUND_ACTION_CODE);
        AssertUtil.notNull(refundRule, "未配置启用的加好友退回规则");
        AssertUtil.isTrue(refundRule.getScore() != null && refundRule.getScore() > 0, "加好友退回规则分值必须为正数");
        scoreRuntimeService.applyScoreChange(senderUserId, refundRule, relationId, remark);
    }

    private Map<Long, UserEntity> getUserMap(Set<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<UserEntity> users = userDao.getListByIds(new ArrayList<>(userIds));
        return users.stream().collect(Collectors.toMap(UserEntity::getId, user -> user));
    }

    private List<GroupedFriendsResponse> groupFriendsByFirstLetter(List<FriendResponse> friends) {
        if (CollUtil.isEmpty(friends)) {
            return Collections.emptyList();
        }

        Map<String, List<FriendResponse>> groupedMap = friends.stream()
                .collect(Collectors.groupingBy(
                        this::getFirstLetter,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        return groupedMap.entrySet().stream()
                .map(entry -> GroupedFriendsResponse.builder()
                        .letter(entry.getKey())
                        .friends(entry.getValue())
                        .build())
                .sorted(Comparator.comparing(GroupedFriendsResponse::getLetter))
                .collect(Collectors.toList());
    }

    private String getFirstLetter(FriendResponse friendResponse) {
        String realName = friendResponse.getRealName();
        if (StrUtil.isBlank(realName)) {
            return "#";
        }

        char firstChar = realName.charAt(0);
        if (isChineseCharacter(firstChar)) {
            String firstLetter = PinyinUtil.getFirstLetter(String.valueOf(firstChar), "");
            return StrUtil.isNotBlank(firstLetter) ? firstLetter.toUpperCase() : "#";
        } else if (Character.isLetter(firstChar)) {
            return String.valueOf(Character.toUpperCase(firstChar));
        } else {
            return "#";
        }
    }

    private boolean isChineseCharacter(char c) {
        return c >= 0x4e00 && c <= 0x9fff;
    }
}
