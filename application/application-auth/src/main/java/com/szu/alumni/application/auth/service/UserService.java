package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.vo.PageResult;
import com.szu.alumni.component.common.vo.user.UserPageVO;

/**
 * 用户信息服务接口
 */
public interface UserService {
    PageResult<UserPageVO> getUserPages(UserPagesRequest request);

    UserEntity getUserById(Long userId);

    Boolean resetPassword(Long userId);
}
