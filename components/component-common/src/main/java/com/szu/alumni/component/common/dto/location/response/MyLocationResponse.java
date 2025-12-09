package com.szu.alumni.component.common.dto.location.response;

import com.szu.alumni.component.common.enums.LocationTypeEnum;
import com.szu.alumni.component.common.enums.VisibilityLevelEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 我的位置响应
 */
@Data
@Accessors(chain = true)
@Schema(description = "我的位置响应")
public class MyLocationResponse {
    
    @Schema(description = "用户ID")
    private Long userId;
    
    @Schema(description = "姓名")
    private String name;
    
    @Schema(description = "头像")
    private String avatar;
    
    @Schema(description = "公司")
    private String company;
    
    @Schema(description = "职位")
    private String position;
    
    @Schema(description = "行业")
    private String industry;

    @Schema(description = "经度（GCJ02坐标系）", example = "114.057868")
    private BigDecimal longitude;

    @Schema(description = "纬度（GCJ02坐标系）", example = "22.543099")
    private BigDecimal latitude;

    @Schema(description = "模糊经度", example = "114.058123")
    private BigDecimal fuzzyLongitude;

    @Schema(description = "模糊纬度", example = "22.543456")
    private BigDecimal fuzzyLatitude;

    @Schema(description = "省份", example = "广东省")
    private String province;

    @Schema(description = "城市", example = "深圳市")
    private String city;

    @Schema(description = "区县", example = "南山区")
    private String district;

    @Schema(description = "详细地址", example = "粤海街道科技园")
    private String address;

    @Schema(description = "定位类型", example = "GPS")
    private LocationTypeEnum locationType;

    @Schema(description = "定位精度（米）", example = "50")
    private Integer accuracy;

    @Schema(description = "是否对外可见", example = "true")
    private Boolean isVisible = true;

    @Schema(description = "可见级别", example = "DISTRICT")
    private VisibilityLevelEnum visibilityLevel;
}

