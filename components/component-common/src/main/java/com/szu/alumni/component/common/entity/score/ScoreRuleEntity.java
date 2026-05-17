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
@TableName("tb_score_rule")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "积分获取配置规则表实体")
public class ScoreRuleEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "行为唯一标识：例如 post 发帖/share 转发/comment 评论/register 注册", example = "post", requiredMode = Schema.RequiredMode.REQUIRED)
    private String actionCode;

    @Schema(description = "行为中文名称", example = "发帖奖励", requiredMode = Schema.RequiredMode.REQUIRED)
    private String actionName;

    @Schema(description = "单次变动积分（正数表示加分，负数表示减分，不能为0）", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer score;

    @Schema(description = "0 无限制 1 每日一次 2 每日限次 3 终身仅一次", example = "0", allowableValues = {"0", "1", "2", "3"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer limitType;

    @Schema(description = "每日限次时有效，最大可参与次数，0=不限制", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer dailyMaxTimes;

    @Schema(description = "状态 1 启用 0 关闭", example = "1", allowableValues = {"0", "1"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    @Schema(description = "排序序号", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer sort;

    @Schema(description = "备注", example = "发帖奖励积分")
    private String remark;
}
