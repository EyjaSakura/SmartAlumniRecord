package com.szu.alumni.application.community.service.impl;

import com.szu.alumni.application.community.service.MemberService;
import com.szu.alumni.component.common.dto.member.response.MemberResponse;
import com.szu.alumni.component.common.entity.member.MemberEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.member.MemberDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberDao memberDao;
    private final UserDao userDao;

    @Override
    public MemberResponse getMemberInfo(Long userId) {
        MemberEntity member = memberDao.getOneByUserId(userId);
        
        if (member == null) {
            log.info("用户未找到会员信息（尚未认证）：userId={}", userId);
            return null;
        }

        String inviterName = null;
        if (member.getInviterId() != null && member.getInviterId() > 0) {
            UserEntity inviter = userDao.getById(member.getInviterId());
            if (inviter != null) {
                inviterName = inviter.getRealName() != null ? inviter.getRealName() : inviter.getNickname();
            }
        }

        return MemberResponse.builder()
                .userId(member.getUserId())
                .inviteCode(member.getInviteCode())
                .inviterId(member.getInviterId())
                .inviterName(inviterName)
                .inviteNum(member.getInviteNum())
                .memberLevel(member.getMemberLevel())
                .memberLevelName(getMemberLevelName(member.getMemberLevel()))
                .createTime(member.getCreateTime())
                .updateTime(member.getUpdateTime())
                .build();
    }

    private String getMemberLevelName(Integer level) {
        if (level == null) {
            return "未知";
        }
        return switch (level) {
            case 0 -> "无";
            case 3 -> "初始会员";
            case 5 -> "青铜会员";
            case 10 -> "白银会员";
            case 20 -> "黄金会员";
            default -> "未知";
        };
    }
}