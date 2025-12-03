package com.szu.alumni.component.common.entity.location;

import com.baomidou.mybatisplus.annotation.*;
import com.szu.alumni.component.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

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
public class LocationEntity extends BaseEntity {
    
    /**
     * 用户ID（唯一）
     */
    private Long userId;
    
    /**
     * 经度（GCJ02坐标系 - 腾讯地图使用）
     */
    private BigDecimal longitude;
    
    /**
     * 纬度（GCJ02坐标系）
     */
    private BigDecimal latitude;
    
    /**
     * 模糊经度（对外显示）
     */
    private BigDecimal fuzzyLongitude;
    
    /**
     * 模糊纬度（对外显示）
     */
    private BigDecimal fuzzyLatitude;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 区县
     */
    private String district;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 定位类型：1-GPS 2-基站 3-WiFi 4-手动
     */
    private Integer locationType;
    
    /**
     * 定位精度（米）
     */
    private Integer accuracy;
    
    /**
     * 是否对外可见：0-隐藏 1-显示
     */
    private Boolean isVisible;
    
    /**
     * 可见级别：1-精确 2-模糊到区 3-模糊到市
     */
    private Integer visibilityLevel;
}

