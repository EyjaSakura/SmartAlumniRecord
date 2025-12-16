package com.szu.alumni.component.common.dto.industry.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 行业分类树形响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "行业分类树形响应")
public class IndustryTreeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    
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
    
    @Schema(description = "子行业列表")
    private List<IndustryTreeResponse> children;
}

