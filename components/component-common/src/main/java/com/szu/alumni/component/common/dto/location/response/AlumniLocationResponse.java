package com.szu.alumni.component.common.dto.location.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 校友位置响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Accessors(chain = true)
@Schema(description = "校友位置信息")
public class AlumniLocationResponse {
    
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
    
    @Schema(description = "经度（模糊后）")
    private BigDecimal longitude;
    
    @Schema(description = "纬度（模糊后）")
    private BigDecimal latitude;
    
    @Schema(description = "距离（米）")
    private Integer distance;
    
    @Schema(description = "省份")
    private String province;
    
    @Schema(description = "城市")
    private String city;
    
    @Schema(description = "区县")
    private String district;
}

