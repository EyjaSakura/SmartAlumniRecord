package com.szu.alumni.application.auth.controller;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 11:00
 */

import com.szu.alumni.application.auth.service.IdentityAuthService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.auth.request.AuthRequestHandlerRequest;
import com.szu.alumni.component.common.dto.auth.request.AuthRequestsPageRequest;
import com.szu.alumni.component.common.dto.auth.request.IdentityAuthSubmitRequest;
import com.szu.alumni.component.common.dto.auth.response.AuthRequestPageResponse;
import com.szu.alumni.component.common.dto.auth.response.IdentityAuthRequestResponse;
import com.szu.alumni.component.common.dto.auth.response.IdentityAuthResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.auth.AuthRequestEntity;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 身份认证控制类
 */
@Slf4j
@RestController
@RequestMapping("/auth/identity")
@RequiredArgsConstructor
public class IdentityAuthController {

    private final IdentityAuthService identityAuthService;

    /**
     * 查询认证信息
     */
    @GetMapping("/status")
    @Operation(summary = "小程序端查询认证信息")
    public Result<IdentityAuthResponse> getIdentityAuth(){
        return Result.success(identityAuthService.getIdentityAuth());
    }

    /**
     * 提交认证请求
     */
    @PostMapping
    @Operation(summary = "小程序端提交认证请求")
    public Result<Boolean> submitIdentityAuth(@RequestBody IdentityAuthSubmitRequest request){
        return Result.success(identityAuthService.submitIdentityAuth(request));
    }

    /**
     * 管理端
     * 分页查询用户认证请求
     */
    @PostMapping("/requests/page")
    @Operation(summary = "管理端分页查询用户认证请求")
    public Result<PageResult<AuthRequestPageResponse>> getIdentityAuthRequestsPage(@RequestBody AuthRequestsPageRequest  request){
        return Result.success(identityAuthService.getIdentityAuthRequestsPage(request));
    }

    /**
     * 管理端
     * 进行用户认证请求处理
     */
    @PostMapping("/requests/handle")
    @Operation(summary = "管理端进行用户认证请求处理")
    @RequirePermission("identity-auth:handle")
    public Result<Boolean> handleIdentityAuthRequest(@RequestBody AuthRequestHandlerRequest request){
        return Result.success(identityAuthService.handleIdentityAuthRequest(request));
    }
}
