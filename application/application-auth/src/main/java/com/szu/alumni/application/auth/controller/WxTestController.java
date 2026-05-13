package com.szu.alumni.application.auth.controller;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 15:25
 */

import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.wx.service.WxContentSecurityService;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用于测试服务端调用微信相关接口
 */
@Slf4j
@RestController
@RequestMapping("/auth/testWx")
@RequiredArgsConstructor
public class WxTestController {

    private final WxContentSecurityService wxContentSecurityService;

    @PostMapping("/checkTextSecurity")
    public Result checkTextSecurity(@RequestParam("content") String content, @RequestParam("openid") String openid) {
        Integer result = wxContentSecurityService.checkTextSecurity(content, openid);
        return Result.success(result);
    }

    @PostMapping("/checkMediaSecurity")
    public Result checkMediaSecurity(@RequestParam("mediaUrl") String mediaUrl, @RequestParam("mediaType") Integer mediaType, @RequestParam("openid") String openid) {
        String result = wxContentSecurityService.checkMediaSecurityAsync(mediaUrl, mediaType, 1, openid);
        return Result.success(result);
    }
}
