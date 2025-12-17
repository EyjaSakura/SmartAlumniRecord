package com.szu.alumni.component.common.dto.city.request;

import lombok.Data;

import java.util.List;

/**
 * 地区城市导入请求
 * 
 * @author SmartAlumniRecord
 */
@Data
public class CityImportRequest {
    
    /**
     * 地区代码
     */
    private String code;
    
    /**
     * 地区名称
     */
    private String name;
    
    /**
     * 邮政编码
     */
    private String post_code;
    
    /**
     * 子级地区（市级）
     */
    private List<CityImportRequest> citys;
    
    /**
     * 子级地区（区县级）
     */
    private List<CityImportRequest> areas;
    
    /**
     * 子级地区（街道/乡镇级）
     */
    private List<CityImportRequest> towns;
}

