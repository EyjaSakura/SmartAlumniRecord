package com.szu.alumni.application.community.service;

import com.szu.alumni.component.common.dto.member.response.MemberResponse;

/**
 * 会员服务接口
 */
public interface MemberService {

    /**
     * 获取当前用户的会员信息
     *
     * @param userId 用户ID
     * @return 会员信息响应
     */
    MemberResponse getMemberInfo(Long userId);
}