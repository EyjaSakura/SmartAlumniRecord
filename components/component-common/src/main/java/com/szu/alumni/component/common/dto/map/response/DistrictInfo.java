package com.szu.alumni.component.common.dto.map.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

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
@Accessors(chain = true)
@Schema(description = "行政区划信息")
public class DistrictInfo {
    
    @Schema(description = "行政区划唯一标识（adcode）")
    private String id;
    
    @Schema(description = "行政区划简称，如'内蒙古'")
    private String name;
    
    @Schema(description = "行政区划全称，如'内蒙古自治区'")
    @JsonProperty("fullname")
    private String fullName;
    
    @Schema(description = "行政区划级别，1:省级，2:市级，3:区县级")
    private Integer level;
    
    @Schema(description = "行政区划中心点坐标")
    private Location location;
    
    @Schema(description = "行政区划拼音，每一下标为一个字的全拼，如：['nei','meng','gu']")
    private List<String> pinyin;
    
    @Schema(description = "子级行政区划在下级数组中的下标位置")
    @JsonProperty("cidx")
    private List<Integer> cidx;
    
    @Schema(description = "下级行政区划列表（新版API返回）")
    private List<DistrictInfo> districts;
    
    @Schema(description = "行政区划轮廓点串，数组每一项为一个多边形")
    private List<List<Double>> polygon;
    
    @Schema(description = "完整区划信息（仅搜索接口返回）")
    private String address;
    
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

