package com.szu.alumni.component.common.dto.location.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 查询附近校友请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Schema(description = "查询附近校友请求")
public class NearbyAlumniRequest {
    
    @NotNull(message = "经度不能为空")
    @Schema(description = "中心点经度", example = "114.057868")
    private BigDecimal longitude;
    
    @NotNull(message = "纬度不能为空")
    @Schema(description = "中心点纬度", example = "22.543099")
    private BigDecimal latitude;
    
    @Min(value = 100, message = "查询半径最小100米")
    @Max(value = 50000, message = "查询半径最大50公里")
    @Schema(description = "查询半径（米）", example = "5000")
    private Integer radius = 5000;
    
    @Schema(description = "行业筛选", example = "互联网")
    private String industry;
    
    @Schema(description = "城市筛选", example = "深圳市")
    private String city;

    @Schema(description = "用户真实名称", example = "叶凡")
    private String realName;
    
    @Schema(description = "学院ID筛选（校友的学院ID需在此列表中）", example = "[1, 2, 3]")
    private List<Long> collegeIds;
    
    @Schema(description = "公司名称筛选（模糊匹配）", example = "腾讯")
    private String company;
    
    @Min(value = 1, message = "页码从1开始")
    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;
    
    @Min(value = 1, message = "每页至少1条")
    @Max(value = 100, message = "每页最多100条")
    @Schema(description = "每页大小", example = "50")
    private Integer pageSize = 50;
}

