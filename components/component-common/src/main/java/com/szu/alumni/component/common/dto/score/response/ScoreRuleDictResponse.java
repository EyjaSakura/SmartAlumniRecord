package com.szu.alumni.component.common.dto.score.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 积分规则字典响应 DTO
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreRuleDictResponse implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "行为唯一标识：例如 post 发帖/share 转发/comment 评论/register 注册", example = "post", requiredMode = Schema.RequiredMode.REQUIRED)
    private String actionCode;

    @Schema(description = "行为中文名称", example = "发帖奖励", requiredMode = Schema.RequiredMode.REQUIRED)
    private String actionName;
}
