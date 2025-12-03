package com.szu.alumni.application.community.service.location;

import com.szu.alumni.component.common.dto.location.request.*;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.page.PageResult;

import java.util.List;

/**
 * 位置服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface LocationService {
    
    /**
     * 添加用户位置（首次添加）
     * 如果用户已有位置信息，则抛出异常
     * 
     * @param request 位置添加请求
     */
    void addLocation(LocationUpdateRequest request);
    
    /**
     * 更新用户位置
     * 如果用户没有位置信息，则抛出异常
     * 
     * @param request 位置更新请求
     */
    void updateLocation(LocationUpdateRequest request);
    
    /**
     * 查询附近校友（分页）
     * 
     * @param request 查询请求
     * @return 附近校友列表
     */
    PageResult<AlumniLocationResponse> getNearbyAlumni(NearbyAlumniRequest request);
    
    /**
     * 查询地图可视区域内的校友
     * 
     * @param request 查询请求
     * @return 校友列表
     */
    List<AlumniLocationResponse> getAlumniInBounds(BoundsQueryRequest request);
    
    /**
     * 更新位置隐私设置
     * 
     * @param request 隐私设置请求
     */
    void updatePrivacySetting(PrivacySettingRequest request);
    
    /**
     * 获取当前用户的位置信息
     * 
     * @return 位置信息
     */
    AlumniLocationResponse getMyLocation();
}

