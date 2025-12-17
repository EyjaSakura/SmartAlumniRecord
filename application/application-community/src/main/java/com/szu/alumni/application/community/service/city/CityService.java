package com.szu.alumni.application.community.service.city;

import com.szu.alumni.component.common.dto.city.request.CityImportRequest;
import com.szu.alumni.component.common.dto.city.response.CityResponse;

import java.util.List;

/**
 * 地区城市服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface CityService {
    
    /**
     * 批量导入地区城市数据
     * 
     * @param cities 地区城市列表（省级数据）
     * @return 导入数量
     */
    Integer importCities(List<CityImportRequest> cities);
    
    /**
     * 根据父级代码查询下一级地区
     * 
     * @param parentCode 父级代码，为空时查询省级地区
     * @return 下一级地区列表
     */
    List<CityResponse> getChildrenByParentCode(String parentCode);
    
    /**
     * 关键字搜索地区
     * 
     * @param keyword 关键词
     * @return 地区列表
     */
    List<CityResponse> searchCities(String keyword);
}

