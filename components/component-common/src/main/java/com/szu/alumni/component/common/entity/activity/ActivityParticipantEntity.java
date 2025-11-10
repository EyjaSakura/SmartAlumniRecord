package com.szu.alumni.component.common.entity.activity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动参与实体类
 * 对应数据库表：tb_activity_participant
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_activity_participant")
@Schema(description = "活动参与实体")
public class ActivityParticipantEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID", example = "1")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "活动ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long activityId;

    @Schema(description = "参与用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "参与状态（1-已报名，2-已签到，3-已取消，4-待审核，5-审核拒绝）", example = "1", allowableValues = {"1", "2", "3", "4", "5"})
    private Integer participantStatus;

    @Schema(description = "携带人数", example = "2")
    private Integer guestCount;

    @Schema(description = "报名备注", example = "期待参加")
    private String registrationRemark;

    @Schema(description = "审核人ID", example = "2")
    private Long approvalUserId;

    @Schema(description = "审核时间", example = "2024-01-01 12:00:00")
    private LocalDateTime approvalTime;

    @Schema(description = "审核备注", example = "审核通过")
    private String approvalRemark;

    @Schema(description = "签到时间", example = "2024-01-01 14:00:00")
    private LocalDateTime checkInTime;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}

