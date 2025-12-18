package com.szu.alumni.component.common.dto.map.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取下级行政区划请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "获取下级行政区划请求")
public class DistrictChildrenRequest {
    
    @Schema(description = "腾讯地图API密钥")
    private String key;
    
    @Schema(description = "父级行政区划ID（不传或传空表示获取全国省级列表）", example = "110000")
    private String id;
    
    @Schema(description = "是否返回行政区划轮廓点串，0:不返回，1:固定3公里抽稀，2:支持多种抽稀粒度，3:获取乡镇/街道轮廓", example = "0")
    private Integer getPolygon;
    
    @Schema(description = "轮廓点串的抽稀精度（仅get_polygon=2时支持），单位米，可选值：100,500,1000,3000", example = "1000")
    private Integer maxOffset;
    
    @Schema(description = "返回格式，json或jsonp", example = "json")
    private String output;
    
    @Schema(description = "JSONP回调函数名")
    private String callback;
}

