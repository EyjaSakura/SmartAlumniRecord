package com.szu.alumni.application.auth.controller;

import com.szu.alumni.component.aop.annotation.RequirePermission;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 个人资料管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth/profile")
@RequiredArgsConstructor
@RequirePermission("profile")
@Tag(name = "个人资料管理", description = "个人资料管理")
public class ProfileController {
}
