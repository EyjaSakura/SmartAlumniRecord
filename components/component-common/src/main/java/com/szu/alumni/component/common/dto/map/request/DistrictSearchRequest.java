package com.szu.alumni.component.common.dto.map.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 行政区划搜索请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "行政区划搜索请求")
public class DistrictSearchRequest {
    
    @Schema(description = "腾讯地图API密钥")
    private String key;
    
    @Schema(description = "搜索关键词：支持输入文本关键词或行政区划代码(adcode)，多个adcode用英文逗号分隔", required = true, example = "北京")
    private String keyword;
    
    @Schema(description = "是否返回行政区划轮廓点串，0:不返回，1:固定3公里抽稀，2:支持多种抽稀粒度（仅keyword为单个adcode时生效）", example = "0")
    private Integer getPolygon;
    
    @Schema(description = "轮廓点串的抽稀精度（仅get_polygon=2时支持），单位米，可选值：100,500,1000,3000", example = "1000")
    private Integer maxOffset;
    
    @Schema(description = "返回格式，json或jsonp", example = "json")
    private String output;
    
    @Schema(description = "JSONP回调函数名")
    private String callback;
}

