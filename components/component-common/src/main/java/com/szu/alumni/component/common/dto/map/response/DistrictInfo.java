package com.szu.alumni.component.common.dto.map.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 行政区划信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "行政区划信息")
public class DistrictInfo {
    
    @Schema(description = "行政区划唯一标识")
    private String id;
    
    @Schema(description = "行政区划名称")
    private String name;
    
    @Schema(description = "行政区划全称")
    @JsonProperty("fullname")
    private String fullName;
    
    @Schema(description = "行政区划中心点坐标")
    private Location location;
    
    @Schema(description = "行政区划拼音")
    private String pinyin;
    
    @Schema(description = "行政区划简称")
    @JsonProperty("cidx")
    private List<String> cityIndex;
    
    @Schema(description = "下级行政区划列表")
    private List<DistrictInfo> children;
    
    @Schema(description = "行政区划轮廓点串")
    private List<List<Location>> polygon;
    
    /**
     * 坐标信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "坐标信息")
    public static class Location {
        
        @Schema(description = "纬度")
        private Double lat;
        
        @Schema(description = "经度")
        private Double lng;
    }
}

