package com.szu.alumni.application.community.controller.location;

import com.szu.alumni.application.community.service.location.LocationService;
import com.szu.alumni.component.aop.annotation.ScoreOperation;
import com.szu.alumni.component.common.dto.location.request.LocationUpdateRequest;
import com.szu.alumni.component.common.dto.location.request.NearbyAlumniRequest;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.location.response.MyLocationResponse;
import com.szu.alumni.component.common.dto.map.response.DistrictInfo;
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
     * 更新用户位置
     * 
     * @param request 位置更新请求
     * @return 操作结果
     */
    @PutMapping("/update")
    @RequireLogin
    @ScoreOperation("location_complete")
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
    @Operation(summary = "查询附近校友", description = "根据位置和半径查询附近的校友，支持学院、公司等条件筛选")
    public Result<PageResult<AlumniLocationResponse>> getNearbyAlumni(
            @Valid @RequestBody NearbyAlumniRequest request) {
        log.debug("查询附近校友：lng={}, lat={}, radius={}, collegeIds={}, company={}, pageNum={}", 
            request.getLongitude(), request.getLatitude(), request.getRadius(), 
            request.getCollegeIds(), request.getCompany(), request.getPageNum());
        
        PageResult<AlumniLocationResponse> result = locationService.getNearbyAlumni(request);
        
        return Result.success(result);
    }

    /**
     * 获取我的位置信息
     * 
     * @return 位置信息
     */
    @GetMapping("/my")
    @RequireLogin
    @Operation(summary = "获取我的位置", description = "查询当前用户的位置信息")
    public Result<MyLocationResponse> getMyLocation() {
        log.debug("查询我的位置");

        MyLocationResponse result = locationService.getMyLocation();
        
        return Result.success(result);
    }

    /**
     * 获取行政区划信息
     */
    @GetMapping("/region")
    @Operation(summary = "获取行政区划信息", description = "查询行政区划信息")
    public Result<List<DistrictInfo>> getRegion(@RequestParam String parentId) {
        log.debug("查询行政区划信息");

        List<DistrictInfo> result = locationService.getRegion(parentId);

        return Result.success(result);
    }

    /**
     * 关键字搜索行政区划
     */
    @GetMapping("/region/search")
    @Operation(summary = "关键字搜索行政区划", description = "根据关键字搜索行政区划")
    public Result<List<DistrictInfo>> searchRegion(@RequestParam String keyword) {
        log.debug("关键字搜索行政区划");
        List<DistrictInfo> result = locationService.searchRegion(keyword);
        return Result.success(result);
    }
}

