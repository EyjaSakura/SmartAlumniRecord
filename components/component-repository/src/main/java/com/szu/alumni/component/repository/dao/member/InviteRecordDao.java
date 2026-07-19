package com.szu.alumni.component.repository.dao.member;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.member.InviteRecordEntity;

import java.util.List;

/**
 * 邀请明细记录表的数据库访问接口
 */
public interface InviteRecordDao extends IService<InviteRecordEntity> {

    /**
     * 根据被邀请人用户ID查询邀请记录
     *
     * @param inviteeUserId 被邀请人用户ID
     * @return 邀请记录实体
     */
    InviteRecordEntity getOneByInviteeUserId(Long inviteeUserId);

    /**
     * 根据邀请人用户ID查询邀请记录列表
     *
     * @param inviterUserId 邀请人用户ID
     * @return 邀请记录列表
     */
    List<InviteRecordEntity> listByInviterUserId(Long inviterUserId);

    /**
     * 判断被邀请人是否已存在邀请记录
     *
     * @param inviteeUserId 被邀请人用户ID
     * @return 是否存在
     */
    boolean existsByInviteeUserId(Long inviteeUserId);
}