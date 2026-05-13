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
@TableName("tb_user_score")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户积分主表实体")
public class UserScoreEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户唯一 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "当前可用积分", example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer availableScore;

    @Schema(description = "累计获得积分", example = "500", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalIncome;

    @Schema(description = "累计消耗/扣除积分", example = "400", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalExpend;
}
