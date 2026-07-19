package com.szu.alumni.component.repository.dao.member;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.member.MemberEntity;

import java.util.List;

/**
 * 会员信息表的数据库访问接口
 */
public interface MemberDao extends IService<MemberEntity> {

    /**
     * 根据用户ID查询会员信息
     *
     * @param userId 用户ID
     * @return 会员实体
     */
    MemberEntity getOneByUserId(Long userId);

    /**
     * 根据邀请码查询会员信息
     *
     * @param inviteCode 邀请码
     * @return 会员实体
     */
    MemberEntity getOneByInviteCode(String inviteCode);

    /**
     * 根据上级邀请人ID查询会员列表
     *
     * @param inviterId 邀请人ID
     * @return 会员列表
     */
    List<MemberEntity> listByInviterId(Long inviterId);

    /**
     * 根据会员等级查询会员列表
     *
     * @param memberLevel 会员等级
     * @return 会员列表
     */
    List<MemberEntity> listByMemberLevel(Integer memberLevel);

    /**
     * 增加邀请人数
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean increaseInviteNum(Long userId);
}