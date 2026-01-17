package com.szu.alumni.application.community.service.location;

import com.szu.alumni.component.common.dto.location.request.LocationUpdateRequest;
import com.szu.alumni.component.common.dto.location.request.NearbyAlumniRequest;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.location.response.MyLocationResponse;
import com.szu.alumni.component.common.dto.map.response.DistrictInfo;
import com.szu.alumni.component.common.dto.page.PageResult;

import java.util.List;

/**
 * 位置服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface LocationService {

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
     * 获取当前用户的位置信息
     * 
     * @return 位置信息
     */
    MyLocationResponse getMyLocation();

    /**
     * 获取地区信息
     * @param parentId 父级ID
     * @return 地区信息
     */
    List<DistrictInfo> getRegion(String parentId);

    /**
     * 搜索地区
     * @param keyword 关键词
     * @return 地区信息
     */
    List<DistrictInfo> searchRegion(String keyword);

    /**
     * 获取某个校友的位置信息
     * @param userId 校友ID
     */
    AlumniLocationResponse getAlumniLocation(Long userId);
}

