package com.szu.alumni.application.auth.service;

import com.szu.alumni.component.common.dto.auth.request.AuthRequestHandlerRequest;
import com.szu.alumni.component.common.dto.auth.request.AuthRequestsPageRequest;
import com.szu.alumni.component.common.dto.auth.request.IdentityAuthSubmitRequest;
import com.szu.alumni.component.common.dto.auth.response.AuthRequestPageResponse;
import com.szu.alumni.component.common.dto.auth.response.IdentityAuthResponse;
import com.szu.alumni.component.common.dto.page.PageResult;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 11:01
 */
public interface IdentityAuthService {
    /**
     * 获取用户认证状态
     *
     * @return 认证状态
     */
    IdentityAuthResponse getIdentityAuth();

    /**
     * 提交认证请求
     * @param request 认证请求
     * @return 提交结果
     */
    Boolean submitIdentityAuth(IdentityAuthSubmitRequest request);

    /**
     * 管理端
     * 分页查询用户认证请求
     * @param request 分页请求
     * @return 分页结果
     */
    PageResult<AuthRequestPageResponse> getIdentityAuthRequestsPage(AuthRequestsPageRequest request);

    /**
     * 管理端
     * 进行用户认证请求处理
     * @param request 处理请求
     * @return 处理结果
     */
    Boolean handleIdentityAuthRequest(AuthRequestHandlerRequest request);
}
