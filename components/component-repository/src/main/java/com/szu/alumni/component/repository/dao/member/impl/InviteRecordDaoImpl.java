package com.szu.alumni.component.repository.dao.member.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.member.InviteRecordEntity;
import com.szu.alumni.component.repository.dao.member.InviteRecordDao;
import com.szu.alumni.component.repository.mapper.InviteRecordMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InviteRecordDaoImpl extends ServiceImpl<InviteRecordMapper, InviteRecordEntity> implements InviteRecordDao {

    @Override
    public InviteRecordEntity getOneByInviteeUserId(Long inviteeUserId) {
        return lambdaQuery()
                .eq(InviteRecordEntity::getInviteeUserId, inviteeUserId)
                .one();
    }

    @Override
    public List<InviteRecordEntity> listByInviterUserId(Long inviterUserId) {
        return lambdaQuery()
                .eq(InviteRecordEntity::getInviterUserId, inviterUserId)
                .list();
    }

    @Override
    public boolean existsByInviteeUserId(Long inviteeUserId) {
        return lambdaQuery()
                .eq(InviteRecordEntity::getInviteeUserId, inviteeUserId)
                .exists();
    }
}