package com.szu.alumni.component.common.dto.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 推荐帖子请求对象
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "推荐帖子请求")
public class RecommendPostRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "页码，从1开始", example = "1")
    @Builder.Default
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "20")
    @Builder.Default
    private Integer pageSize = 20;

    @Schema(description = "推荐场景", example = "HOMEPAGE", 
            allowableValues = {"HOMEPAGE", "EXPLORE", "FOLLOW"})
    private String scene;

    @Schema(description = "是否包含调试信息（仅开发环境）", example = "false")
    @Builder.Default
    private Boolean includeDebugInfo = false;
}
