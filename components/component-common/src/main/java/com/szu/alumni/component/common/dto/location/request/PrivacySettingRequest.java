package com.szu.alumni.component.common.dto.location.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 位置隐私设置请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Schema(description = "位置隐私设置请求")
public class PrivacySettingRequest {
    
    @NotNull(message = "是否可见不能为空")
    @Schema(description = "是否对外可见", example = "true")
    private Boolean isVisible;
    
    @Min(value = 1, message = "可见级别：1-精确 2-区域 3-城市")
    @Max(value = 3, message = "可见级别：1-精确 2-区域 3-城市")
    @Schema(description = "可见级别：1-精确(10米) 2-模糊到区(1公里) 3-模糊到市(5公里)", example = "2")
    private Integer visibilityLevel;
}

