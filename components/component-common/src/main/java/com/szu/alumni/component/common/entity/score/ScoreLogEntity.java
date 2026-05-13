package com.szu.alumni.component.common.entity.score;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_score_log")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "积分变动流水明细表实体")
public class ScoreLogEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "关联行为标识", example = "post", requiredMode = Schema.RequiredMode.REQUIRED)
    private String actionCode;

    @Schema(description = "变动积分：正数加 负数扣", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer changeScore;

    @Schema(description = "变动后剩余可用积分", example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer afterScore;

    @Schema(description = "关联业务 ID：帖子 ID/订单 ID/活动 ID/无则 0", example = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long relationId;

    @Schema(description = "1 系统奖励 2 积分消耗 3 后台人工操作", example = "1", allowableValues = {"1", "2", "3"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer logType;

    @Schema(description = "流水备注说明", example = "发帖奖励积分")
    private String remark;
}
