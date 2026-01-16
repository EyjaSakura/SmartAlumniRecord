package com.szu.alumni.application.community.service.card.impl;

import com.szu.alumni.application.community.service.card.CardService;
import com.szu.alumni.application.community.service.friend.FriendService;
import com.szu.alumni.component.common.dto.card.response.CardResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 16:14
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final UserDao userDao;
    private final FriendService friendService;
    /**
     * 获取名片
     *
     * @param userId 用户ID
     * @return 名片
     */
    @Override
    public CardResponse getCard(Long userId) {
        // 获取当前用户id
        Long currentUserId = UserContextHolder.getUserId();
        // 获取要查看用户的信息
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);

        // 判断好友关系
        Boolean friend = friendService.isFriend(currentUserId, userId);
        return CardResponse.builder()
                .isFriend(friend)
                .userId(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .companyName(user.getCompanyName())
                .jobTitle(user.getJobTitle())
                .industry(user.getIndustry())
                .province(user.getProvince())
                .city(user.getCity())
                .district(user.getDistrict())
                .address(user.getAddress())
                .longitude(user.getLongitude())
                .latitude(user.getLatitude())
                .bio(user.getBio())
                .realName(friend? user.getRealName() : null)
                .email(friend? user.getEmail() : null)
                .phone(friend? user.getPhone() : null)
                .qq(friend? user.getQq() : null)
                .wechat(friend? user.getWechat() : null)
                .build();
    }
}
