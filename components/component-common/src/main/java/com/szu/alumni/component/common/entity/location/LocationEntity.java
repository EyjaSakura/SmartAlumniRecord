package com.szu.alumni.component.common.entity.location;

import com.baomidou.mybatisplus.annotation.*;
import com.szu.alumni.component.common.entity.BaseEntity;
import com.szu.alumni.component.common.enums.LocationTypeEnum;
import com.szu.alumni.component.common.enums.VisibilityLevelEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 用户位置实体
 * 
 * @author SmartAlumniRecord
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("user_location")
@Schema(description = "用户位置实体")
public class LocationEntity extends BaseEntity {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户ID（唯一）
     */
    @Schema(description = "用户ID", example = "10001")
    private Long userId;
    
    /**
     * 经度（GCJ02坐标系 - 腾讯地图使用）
     */
    @Schema(description = "经度（GCJ02坐标系）", example = "114.057868")
    private BigDecimal longitude;
    
    /**
     * 纬度（GCJ02坐标系）
     */
    @Schema(description = "纬度（GCJ02坐标系）", example = "22.543099")
    private BigDecimal latitude;
    
    /**
     * 模糊经度（对外显示）
     */
    @Schema(description = "模糊经度", example = "114.058123")
    private BigDecimal fuzzyLongitude;
    
    /**
     * 模糊纬度（对外显示）
     */
    @Schema(description = "模糊纬度", example = "22.543456")
    private BigDecimal fuzzyLatitude;
    
    /**
     * 省份
     */
    @Schema(description = "省份", example = "广东省")
    private String province;
    
    /**
     * 城市
     */
    @Schema(description = "城市", example = "深圳市")
    private String city;
    
    /**
     * 区县
     */
    @Schema(description = "区县", example = "南山区")
    private String district;
    
    /**
     * 详细地址
     */
    @Schema(description = "详细地址", example = "粤海街道科技园")
    private String address;
    
    /**
     * 定位类型：1-GPS 2-基站 3-WiFi 4-手动
     */
    @Schema(description = "定位类型", example = "GPS")
    private LocationTypeEnum locationType;
    
    /**
     * 定位精度（米）
     */
    @Schema(description = "定位精度（米）", example = "50")
    private Integer accuracy;
    
    /**
     * 是否对外可见：0-隐藏 1-显示
     */
    @Schema(description = "是否对外可见", example = "true")
    private Boolean isVisible = true;
    
    /**
     * 可见级别：1-精确 2-模糊到区 3-模糊到市
     */
    @Schema(description = "可见级别", example = "DISTRICT")
    private VisibilityLevelEnum visibilityLevel;
}

