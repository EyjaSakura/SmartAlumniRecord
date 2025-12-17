package com.szu.alumni.component.common.dto.industry.response;

import com.szu.alumni.component.common.entity.company.IndustryEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 行业分类响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "行业分类响应")
public class IndustryResponse {
    
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "行业代码")
    private String code;
    
    @Schema(description = "行业名称")
    private String name;
    
    @Schema(description = "父级代码")
    private String parentCode;
    
    @Schema(description = "层级")
    private Integer level;
    
    @Schema(description = "完整路径")
    private String fullPath;

    /**
     * from Industry
     * @param entity 行业实体
     * @return 行业响应
     */
    public static IndustryResponse from(IndustryEntity entity) {
        return IndustryResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .parentCode(entity.getParentCode())
                .level(entity.getLevel())
                .fullPath(entity.getFullPath())
                .build();
    }
}

