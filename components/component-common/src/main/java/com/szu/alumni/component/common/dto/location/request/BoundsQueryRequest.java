package com.szu.alumni.component.common.dto.location.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 地图可视区域查询请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Schema(description = "地图可视区域查询请求")
public class BoundsQueryRequest {
    
    @NotNull(message = "西南角经度不能为空")
    @Schema(description = "西南角经度", example = "114.050000")
    private BigDecimal southWestLng;
    
    @NotNull(message = "西南角纬度不能为空")
    @Schema(description = "西南角纬度", example = "22.540000")
    private BigDecimal southWestLat;
    
    @NotNull(message = "东北角经度不能为空")
    @Schema(description = "东北角经度", example = "114.060000")
    private BigDecimal northEastLng;
    
    @NotNull(message = "东北角纬度不能为空")
    @Schema(description = "东北角纬度", example = "22.550000")
    private BigDecimal northEastLat;
    
    @Schema(description = "行业筛选", example = "互联网")
    private String industry;
    
    @Schema(description = "城市筛选", example = "深圳市")
    private String city;
}

