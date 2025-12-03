package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.dto.user.response.NoAdminUserPageResponse;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.dto.page.PageResult;

/**
 * 用户信息服务接口
 */
public interface UserService {
    /**
     * 获取用户分页信息 不含管理员
     * 返回基本信息 + 校友档案信息
     * @param request 请求参数
     * @return 分页结果
     */
    PageResult<NoAdminUserPageResponse> getNoAdminUserPages(UserPagesRequest request);

    UserEntity getUserById(Long userId);


}
