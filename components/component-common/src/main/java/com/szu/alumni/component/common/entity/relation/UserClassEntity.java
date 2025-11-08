package com.szu.alumni.component.common.entity.relation;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 用户班级关联实体类
 * 对应数据库表：tb_user_class
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_user_class")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户班级关联实体")
public class UserClassEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "班级ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long classId;

    @Schema(description = "加入方式（1-系统录入，2-用户申请）", example = "1", allowableValues = {"1", "2"})
    private Integer joinType;

    @Schema(description = "审核状态（1-待审核，2-已通过，3-已拒绝）", example = "2", allowableValues = {"1", "2", "3"})
    private Integer verifyStatus;

    @Schema(description = "审核人ID", example = "123")
    private Long verifyUserId;

    @Schema(description = "审核时间", example = "2024-01-01 12:00:00")
    private LocalDateTime verifyTime;

    @Schema(description = "审核备注", example = "通过审核")
    private String verifyRemark;

    @Schema(description = "加入时间", example = "2024-01-01 12:00:00")
    private LocalDateTime joinTime;
}

