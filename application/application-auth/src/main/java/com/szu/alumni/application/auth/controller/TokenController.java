package com.szu.alumni.application.auth.controller;

import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.auth.service.TokenService;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.auth.util.DeviceInfo;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Token管理控制器
 * 提供Token管理相关接口：设备列表、强制下线、踢出设备等
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequirePermission("token")
@RequestMapping("/auth/token")
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokenService;

    /**
     * 获取当前用户的设备列表
     *
     * @return 设备列表
     */
    @GetMapping("/devices")
    @RequirePermission("token:get:devices")
    @Operation(summary = "获取当前用户的设备列表", description = "[token:get:devices] 获取当前用户的设备列表")
    public Result<List<DeviceInfo>> getDeviceList() {
        Long userId = UserContextHolder.getUserId();
        List<DeviceInfo> devices = tokenService.getDeviceList(userId);
        return Result.success(devices);
    }

    /**
     * 踢出指定设备
     *
     * @param deviceId 设备ID
     * @return 操作结果
     */
    @DeleteMapping("/devices/{deviceId}")
    @RequirePermission("token:devices:kick")
    @Operation(summary = "踢出指定设备", description = "[token:devices:kick] 踢出指定设备")
    public Result<Boolean> kickDevice(@PathVariable String deviceId) {
        Long userId = UserContextHolder.getUserId();
        tokenService.kickDevice(userId, deviceId);
        log.info("用户踢出设备: userId={}, deviceId={}", userId, deviceId);
        return Result.success("设备已踢出", true);
    }

    /**
     * 踢出其他所有设备（保留当前设备）
     *
     * @param currentDeviceId 当前设备ID（从请求头获取）
     * @return 操作结果
     */
    @DeleteMapping("/devices/others")
    @RequirePermission("token:devices:kick-others")
    @Operation(summary = "踢出其他所有设备", description = "[token:devices:kick-others] 踢出其他所有设备，保留当前设备")
    public Result<Boolean> kickOtherDevices(@RequestHeader(value = "X-Device-Id", required = false) String currentDeviceId) {
        Long userId = UserContextHolder.getUserId();
        
        // 如果没有传入设备ID，尝试从设备列表中获取最新的设备
        if (currentDeviceId == null) {
            List<DeviceInfo> devices = tokenService.getDeviceList(userId);
            if (!devices.isEmpty()) {
                currentDeviceId = devices.getFirst().getDeviceId();
            }
        }
        
        if (currentDeviceId != null) {
            tokenService.kickOtherDevices(userId, currentDeviceId);
            log.info("用户踢出其他设备: userId={}, currentDeviceId={}", userId, currentDeviceId);
        }
        
        return Result.success("其他设备已踢出", true);
    }

    /**
     * 强制下线指定用户（管理员功能）
     *
     * @param userId 用户ID
     * @return 操作结果
     */
    @PostMapping("/force-logout/{userId}")
    @RequirePermission("token:devices:logout-user")
    @Operation(summary = "强制下线指定用户", description = "[token:force:logout] 管理员强制下线指定用户")
    public Result<Boolean> forceLogout(@PathVariable Long userId) {
        tokenService.forceLogout(userId);
        log.info("管理员强制下线用户: userId={}, operatorId={}", userId, UserContextHolder.getUserId());
        return Result.success("用户已强制下线", true);
    }
}

