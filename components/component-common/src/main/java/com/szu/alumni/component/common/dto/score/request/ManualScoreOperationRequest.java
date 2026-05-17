package com.szu.alumni.component.common.dto.score.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 后台手工积分操作请求
 *
 * @author SmartAlumniRecord
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManualScoreOperationRequest implements Serializable, ScoreOperationParam {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "积分归属用户ID", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "积分归属用户ID不能为空")
    private Long userId;

    @Schema(description = "关联业务ID，默认0", example = "0")
    private Long relationId;

    @Schema(description = "积分流水备注", example = "后台人工积分调整")
    private String remark;

    /**
     * 获取积分归属用户ID
     *
     * @return 用户ID
     */
    @Override
    public Long getScoreUserId() {
        return userId;
    }

    /**
     * 获取积分关联业务ID
     *
     * @return 关联业务ID
     */
    @Override
    public Long getScoreRelationId() {
        return relationId;
    }

    /**
     * 获取积分备注
     *
     * @return 积分备注
     */
    @Override
    public String getScoreRemark() {
        return remark;
    }
}

