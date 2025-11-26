package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.user.request.CreateCollegeAdminRequest;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.dto.user.response.UserPageResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.dto.page.PageResult;

/**
 * 用户信息服务接口
 */
public interface UserService {
    PageResult<UserPageResponse> getUserPages(UserPagesRequest request);

    UserEntity getUserById(Long userId);

    Boolean resetPassword(Long userId);

    boolean createCollegeAdmin(CreateCollegeAdminRequest request);
}
