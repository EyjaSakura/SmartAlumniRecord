package com.szu.alumni.component.common.dto.city.response;

import com.szu.alumni.component.common.entity.company.CityEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 地区城市响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "地区城市响应")
public class CityResponse {
    
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "地区代码")
    private String code;
    
    @Schema(description = "地区名称")
    private String name;
    
    @Schema(description = "邮政编码")
    private String postCode;
    
    @Schema(description = "父级代码")
    private String parentCode;
    
    @Schema(description = "层级")
    private Integer level;
    
    @Schema(description = "完整路径")
    private String fullPath;
    
    /**
     * 从实体类转换
     */
    public static CityResponse from(CityEntity entity) {
        return CityResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .postCode(entity.getPostCode())
                .parentCode(entity.getParentCode())
                .level(entity.getLevel())
                .fullPath(entity.getFullPath())
                .build();
    }
}

