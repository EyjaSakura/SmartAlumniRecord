package com.szu.alumni.application.community.controller.location;

import com.szu.alumni.application.community.service.location.LocationService;
import com.szu.alumni.component.common.dto.location.request.*;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.framework.auth.annotation.RequireLogin;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地图位置控制器
 * 提供校友位置查询和管理功能
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/location")
@RequiredArgsConstructor
@Tag(name = "地图位置管理", description = "校友人脉地图相关接口")
public class LocationController {
    
    private final LocationService locationService;
    
    /**
     * 添加用户位置（首次添加）
     * 
     * @param request 位置添加请求
     * @return 操作结果
     */
    @PostMapping("/add")
    @RequireLogin
    @Operation(summary = "添加用户位置", description = "首次添加用户的地理位置信息，如果已存在则返回错误")
    public Result<Void> addLocation(@Valid @RequestBody LocationUpdateRequest request) {
        log.info("添加位置请求：lng={}, lat={}, city={}", 
            request.getLongitude(), request.getLatitude(), request.getCity());
        
        locationService.addLocation(request);
        
        return Result.success();
    }
    
    /**
     * 更新用户位置
     * 
     * @param request 位置更新请求
     * @return 操作结果
     */
    @PutMapping("/update")
    @RequireLogin
    @Operation(summary = "更新用户位置", description = "更新当前用户的地理位置信息，如果未添加位置则返回错误")
    public Result<Void> updateLocation(@Valid @RequestBody LocationUpdateRequest request) {
        log.info("更新位置请求：lng={}, lat={}, city={}", 
            request.getLongitude(), request.getLatitude(), request.getCity());
        
        locationService.updateLocation(request);
        
        return Result.success();
    }
    
    /**
     * 查询附近校友
     * 
     * @param request 查询请求
     * @return 附近校友列表
     */
    @PostMapping("/nearby")
    @RequireLogin
    @Operation(summary = "查询附近校友", description = "根据位置和半径查询附近的校友")
    public Result<PageResult<AlumniLocationResponse>> getNearbyAlumni(
            @Valid @RequestBody NearbyAlumniRequest request) {
        log.debug("查询附近校友：lng={}, lat={}, radius={}, pageNum={}", 
            request.getLongitude(), request.getLatitude(), request.getRadius(), request.getPageNum());
        
        PageResult<AlumniLocationResponse> result = locationService.getNearbyAlumni(request);
        
        return Result.success(result);
    }
    
    /**
     * 查询地图可视区域内的校友
     * 
     * @param request 查询请求
     * @return 校友列表
     */
    @PostMapping("/bounds")
    @RequireLogin
    @Operation(summary = "查询地图可视区域内校友", description = "根据地图显示的矩形范围查询校友")
    public Result<List<AlumniLocationResponse>> getAlumniInBounds(
            @Valid @RequestBody BoundsQueryRequest request) {
        log.debug("查询可视区域内校友：西南({}, {}), 东北({}, {})",
            request.getSouthWestLng(), request.getSouthWestLat(),
            request.getNorthEastLng(), request.getNorthEastLat());
        
        List<AlumniLocationResponse> result = locationService.getAlumniInBounds(request);
        
        return Result.success(result);
    }
    
    /**
     * 更新位置隐私设置
     * 
     * @param request 隐私设置请求
     * @return 操作结果
     */
    @PutMapping("/privacy")
    @RequireLogin
    @Operation(summary = "更新位置隐私设置", description = "设置位置可见性和模糊级别")
    public Result<Void> updatePrivacySetting(@Valid @RequestBody PrivacySettingRequest request) {
        log.info("更新隐私设置：isVisible={}, level={}", 
            request.getIsVisible(), request.getVisibilityLevel());
        
        locationService.updatePrivacySetting(request);
        
        return Result.success();
    }
    
    /**
     * 获取我的位置信息
     * 
     * @return 位置信息
     */
    @GetMapping("/my")
    @RequireLogin
    @Operation(summary = "获取我的位置", description = "查询当前用户的位置信息")
    public Result<AlumniLocationResponse> getMyLocation() {
        log.debug("查询我的位置");
        
        AlumniLocationResponse result = locationService.getMyLocation();
        
        return Result.success(result);
    }
}

