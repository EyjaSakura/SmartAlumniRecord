package com.szu.alumni.component.common.dto.map.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取省市区列表请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "获取省市区列表请求")
public class DistrictListRequest {
    
    @Schema(description = "腾讯地图API密钥")
    private String key;
    
    @Schema(description = "返回数据结构类型，1:省市区三级；2:省市二级；3:省级", example = "1")
    @Builder.Default
    private String structType = "1";
    
    @Schema(description = "返回格式，json或jsonp", example = "json")
    private String output;
    
    @Schema(description = "JSONP回调函数名")
    private String callback;
}

