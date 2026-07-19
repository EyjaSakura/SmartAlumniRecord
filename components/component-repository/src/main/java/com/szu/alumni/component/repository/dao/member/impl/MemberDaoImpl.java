package com.szu.alumni.component.repository.dao.member.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.member.MemberEntity;
import com.szu.alumni.component.repository.dao.member.MemberDao;
import com.szu.alumni.component.repository.mapper.MemberMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberDaoImpl extends ServiceImpl<MemberMapper, MemberEntity> implements MemberDao {

    @Override
    public MemberEntity getOneByUserId(Long userId) {
        return lambdaQuery()
                .eq(MemberEntity::getUserId, userId)
                .one();
    }

    @Override
    public MemberEntity getOneByInviteCode(String inviteCode) {
        return lambdaQuery()
                .eq(MemberEntity::getInviteCode, inviteCode)
                .one();
    }

    @Override
    public List<MemberEntity> listByInviterId(Long inviterId) {
        return lambdaQuery()
                .eq(MemberEntity::getInviterId, inviterId)
                .list();
    }

    @Override
    public List<MemberEntity> listByMemberLevel(Integer memberLevel) {
        return lambdaQuery()
                .eq(MemberEntity::getMemberLevel, memberLevel)
                .list();
    }

    @Override
    public boolean increaseInviteNum(Long userId) {
        return lambdaUpdate()
                .eq(MemberEntity::getUserId, userId)
                .setSql("invite_num = invite_num + 1")
                .update();
    }
}