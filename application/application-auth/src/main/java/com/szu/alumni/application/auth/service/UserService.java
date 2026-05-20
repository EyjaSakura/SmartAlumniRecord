package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.user.request.CreatePublishPostUserRequest;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.dto.user.response.NoAdminUserPageResponse;
import com.szu.alumni.component.common.dto.user.response.PublishPostUserInfoResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.dto.page.PageResult;

import java.util.List;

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

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoResponse getUserInfoById(Long userId);


    /**
     * 改变用户 启用禁用状态
     * @param userId 用户ID
     * @return 是否成功
     */
    Boolean changeUserStatus(Long userId,Integer status);

    /**
     * 获取所有发布帖子的用户
     * @return 用户列表
     */
    List<PublishPostUserInfoResponse> getPublishPostUser();

    /**
     * 创建后台发帖用户
     * @return 创建的用户列表
     */
    PublishPostUserInfoResponse createPublishPostUser(CreatePublishPostUserRequest request);
}
