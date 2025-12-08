package com.szu.alumni.component.common.dto.location.request;

import com.szu.alumni.component.common.enums.LocationTypeEnum;
import com.szu.alumni.component.common.enums.VisibilityLevelEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 位置更新请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Schema(description = "位置更新请求")
public class LocationUpdateRequest {
    
    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180.0", message = "经度范围不合法，经度范围应该在：-180 ~ 180")
    @DecimalMax(value = "180.0", message = "经度范围不合法，经度范围应该在：-180 ~ 180")
    @Schema(description = "经度（GCJ02坐标系）", example = "114.057868")
    private BigDecimal longitude;
    
    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90.0", message = "纬度范围不合法，纬度范围应该在：-90 ~ 90")
    @DecimalMax(value = "90.0", message = "纬度范围不合法，纬度范围应该在：-90 ~ 90")
    @Schema(description = "纬度（GCJ02坐标系）", example = "22.543099")
    private BigDecimal latitude;
    
    @Schema(description = "省份", example = "广东省")
    private String province;
    
    @Schema(description = "城市", example = "深圳市")
    private String city;
    
    @Schema(description = "区县", example = "南山区")
    private String district;
    
    @Schema(description = "详细地址", example = "粤海街道科技园")
    private String address;
    
    @Schema(description = "定位类型：1-GPS 2-基站 3-WiFi 4-手动", example = "GPS")
    private LocationTypeEnum locationType = LocationTypeEnum.GPS;
    
    @Schema(description = "定位精度（米）", example = "50")
    private Integer accuracy;
    
    @Schema(description = "可见级别：1-精确(10米) 2-模糊到区(1公里) 3-模糊到市(5公里)", example = "DISTRICT")
    private VisibilityLevelEnum visibilityLevel = VisibilityLevelEnum.DISTRICT;

    @Schema(description = "是否对外可见", example = "true")
    private Boolean isVisible = true;
}

