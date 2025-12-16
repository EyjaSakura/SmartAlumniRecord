package com.szu.alumni.component.common.dto.industry.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 行业分类导入请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Schema(description = "行业分类导入请求")
public class IndustryImportRequest {
    
    @Schema(description = "行业代码")
    private String code;
    
    @Schema(description = "行业名称")
    private String name;
    
    @Schema(description = "子行业列表")
    private List<IndustryImportRequest> children;
}

