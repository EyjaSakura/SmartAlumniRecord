package com.szu.alumni.application.community.service.friend.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.friend.FriendService;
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
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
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

    private final FriendshipDao friendshipDao;
    private final FriendRequestDao friendRequestDao;
    private final UserDao userDao;

    /**
     * 获取好友申请列表
     *
     * @param request 请求参数
     * @return 好友申请列表
     */
    @Override
    public PageResult<FriendRequestResponse> getFriendRequestList(FriendRequestPageRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        Page<FriendRequestEntity> requests = friendRequestDao.getRequestByReceiverId(request, userId);

        // 提取发起用户ID列表
        Set<Long> senderIds = requests.getRecords().stream()
                .map(FriendRequestEntity::getSenderId)
                .collect(Collectors.toSet());

        // 将用户信息转换为Map，方便后续查找
        Map<Long, UserEntity> senderMap = getUserMap(senderIds);

        // 转换为响应参数
        List<FriendRequestResponse> responses = requests.getRecords().stream().map(one -> {
            return FriendRequestResponse.builder()
                    .id(one.getId())
                    .senderId(one.getSenderId())
                    .senderRealName(one.getSenderRealName())
                    .senderAvatar(senderMap.get(one.getSenderId()).getAvatar())
                    .receiverId(one.getReceiverId())
                    .message(one.getMessage())
                    .requestStatus(one.getRequestStatus())
                    .createTime(one.getCreateTime())
                    .build();
        }).toList();
        return new PageResult<>(responses, requests.getTotal(), requests.getCurrent(), requests.getSize());
    }

    /**
     * 获取好友列表
     *
     * @return 好友列表
     */
    @Override
    public List<GroupedFriendsResponse> getFriendList() {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        List<FriendshipEntity> friendList = friendshipDao.getFriendList(userId);

        if(friendList.isEmpty())
            return List.of();

        // 提取好友ID列表
        Set<Long> friendIds = friendList.stream()
                .map(FriendshipEntity::getFriendId)
                .collect(Collectors.toSet());

        // 将用户信息转换为Map，方便后续查找
        Map<Long, UserEntity> friendMap = getUserMap(friendIds);

        // 构建FriendResponse列表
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

    /**
     * 发送好友请求
     *
     * @param request 请求参数
     * @return 是否成功
     */
    @Override
    public Boolean sendFriendRequest(CreateFriendRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        // 判断用户是否存在
        UserEntity receiver = userDao.getById(request.getReceiverId());
        AssertUtil.isTrue(receiver != null, ResultCode.USER_NOT_FOUND);
        // 判断是否已存在
        FriendshipEntity ship = friendshipDao.getShip(userId, request.getReceiverId());
        AssertUtil.isNull(ship, ResultCode.FRIENDSHIP_EXIST);

        // 判断是否存在待处理请求
        FriendRequestEntity requestEntity = friendRequestDao.getPendingRequest(userId, request.getReceiverId());
        // 存在则返回成功
        if(requestEntity != null)
            return true;

        UserEntity sender = userDao.getById(userId);
        FriendRequestEntity friendRequest = FriendRequestEntity.builder()
                .senderId(userId)
                .senderRealName(sender.getRealName())
                .receiverId(request.getReceiverId())
                .message(request.getMessage())
                .requestStatus(FriendRequestStatusEnum.PENDING.getCode())
                .build();
        // TODO: 消息实时通知
        return friendRequestDao.save(friendRequest);
    }

    /**
     * 处理好友请求
     *
     * @param request 请求参数
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean handleFriendRequest(HandleFriendRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        // 判断请求是否存在
        FriendRequestEntity requestEntity = friendRequestDao.getById(request.getRequestId());
        AssertUtil.notNull(requestEntity, ResultCode.FRIEND_REQUEST_NOT_FOUND);

        // 判断请求是否属于当前用户
        AssertUtil.isTrue(requestEntity.getReceiverId().equals(userId), ResultCode.FRIEND_REQUEST_NOT_YOURS);

        // 判断请求状态
        AssertUtil.isTrue(requestEntity.getRequestStatus().equals(FriendRequestStatusEnum.PENDING.getCode()), ResultCode.FRIEND_REQUEST_STATUS_ERROR);

        // 更新请求状态
        requestEntity.setRequestStatus(request.getRequestStatus());
        boolean updateRequest = friendRequestDao.updateById(requestEntity);
        AssertUtil.isTrue(updateRequest, ResultCode.BUSINESS_ERROR);

        // 处理接收结果，保存好友关系(双向)
        if(request.getRequestStatus().equals(FriendRequestStatusEnum.ACCEPTED.getCode())) {
            // 检测是否已存在好友关系
            FriendshipEntity existShip = friendshipDao.getShip(userId, requestEntity.getSenderId());
            if(existShip != null)
                return true;
            // 保存接收者与发送者的好友关系
            FriendshipEntity friendship1 = FriendshipEntity.builder()
                    .userId(userId)  // 接收者ID
                    .friendId(requestEntity.getSenderId())  // 发送者ID
                    .build();

            // 保存发送者与接收者的好友关系
            FriendshipEntity friendship2 = FriendshipEntity.builder()
                    .userId(requestEntity.getSenderId())  // 发送者ID
                    .friendId(userId)  // 接收者ID
                    .build();

            // 保存双向好友关系
            boolean saveFriendship1 = friendshipDao.save(friendship1);
            boolean saveFriendship2 = friendshipDao.save(friendship2);

            AssertUtil.isTrue(saveFriendship1 && saveFriendship2, ResultCode.BUSINESS_ERROR);

            return true;
        }
        return true;
    }

    /**
     * 删除好友
     *
     * @param request 请求参数
     * @return 是否成功
     */
    @Override
    public Boolean deleteFriend(DeleteFriendRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        // 双删
        FriendshipEntity ship = friendshipDao.getShip(userId, request.getFriendId());
        FriendshipEntity ship1 = friendshipDao.getShip(request.getFriendId(), userId);
        AssertUtil.isTrue(ship != null && ship1 != null, ResultCode.FRIENDSHIP_NOT_FOUND);
        // 获取要删除的记录ID列表
        List<Long> idsToDelete = Arrays.asList(ship.getId(), ship1.getId());

        // 批量删除好友关系
        boolean delete = friendshipDao.removeBatchByIds(idsToDelete);
        AssertUtil.isTrue(delete, ResultCode.BUSINESS_ERROR);
        return true;
    }

    /**
     * 判断是否为好友
     *
     * @param userId 用户ID
     * @param friendId 好友ID
     */
    @Override
    public Boolean isFriend(Long userId, Long friendId) {
        FriendshipEntity ship = friendshipDao.getShip(userId, friendId);
        return ship != null;
    }

    /**
     * 批量获取用户信息Map
     *
     * @param userIds 用户ID集合
     * @return 用户信息Map
     */
    private Map<Long, UserEntity> getUserMap(Set<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }

        // 批量查询用户信息
        List<UserEntity> users = userDao.getListByIds(new ArrayList<>(userIds));

        // 转换为Map
        return users.stream()
                .collect(Collectors.toMap(UserEntity::getId, user -> user));
    }

    /**
     * 好友按首字母分组
     * @param friends 好友
     * @return 分组后的好友列表
     */
    private List<GroupedFriendsResponse> groupFriendsByFirstLetter(List<FriendResponse> friends) {
        if (CollUtil.isEmpty(friends)) {
            return Collections.emptyList();
        }

        // 按首字母分组
        Map<String, List<FriendResponse>> groupedMap = friends.stream()
                .collect(Collectors.groupingBy(
                        this::getFirstLetter,
                        LinkedHashMap::new, // 保持顺序
                        Collectors.toList()
                ));

        // 转换为GroupedFriendsResponse列表并按字母顺序排序
        return groupedMap.entrySet().stream()
                .map(entry -> GroupedFriendsResponse.builder()
                        .letter(entry.getKey())
                        .friends(entry.getValue())
                        .build())
                .sorted(Comparator.comparing(GroupedFriendsResponse::getLetter))
                .collect(Collectors.toList());
    }

    /**
     * 获取姓名首字母
     * @param friendResponse 好友信息
     * @return 首字母
     */
    private String getFirstLetter(FriendResponse friendResponse) {
        String realName = friendResponse.getRealName();
        if (StrUtil.isBlank(realName)) {
            return "#";
        }

        char firstChar = realName.charAt(0);

        // 判断是否为中文字符
        if (isChineseCharacter(firstChar)) {
            String firstLetter = PinyinUtil.getFirstLetter(String.valueOf(firstChar), "");
            return StrUtil.isNotBlank(firstLetter) ? firstLetter.toUpperCase() : "#";
        }
        // 判断是否为英文字母
        else if (Character.isLetter(firstChar)) {
            return String.valueOf(Character.toUpperCase(firstChar));
        }
        // 其他情况归类到#
        else {
            return "#";
        }
    }

    /**
     * 判断字符是否为中文
     * @param c 字符
     * @return 是否为中文
     */
    private boolean isChineseCharacter(char c) {
        return c >= 0x4e00 && c <= 0x9fff;
    }
}
