package com.szu.alumni.component.common.entity.activity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动实体类
 * 对应数据库表：tb_activity
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_activity")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "活动实体")
public class ActivityEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "活动名称", example = "校友迎新会", requiredMode = Schema.RequiredMode.REQUIRED)
    private String activityName;

    @Schema(description = "发起人用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long creatorUserId;

    @Schema(description = "关联班级ID（可为空）", example = "1")
    private Long classId;

    @Schema(description = "活动类型（1-班级活动，2-校友聚会，3-行业交流，4-其他）", example = "1", allowableValues = {"1", "2", "3", "4"})
    private Integer activityType;

    @Schema(description = "活动封面图", example = "https://example.com/cover.jpg")
    private String coverImage;

    @Schema(description = "活动描述", example = "欢迎各位校友参加...", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "开始时间", example = "2024-01-01 14:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @Schema(description = "结束时间", example = "2024-01-01 18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime endTime;

    @Schema(description = "报名截止时间", example = "2023-12-31 23:59:59")
    private LocalDateTime registrationDeadline;

    @Schema(description = "省份", example = "广东省")
    private String province;

    @Schema(description = "城市", example = "深圳市")
    private String city;

    @Schema(description = "区/县", example = "南山区")
    private String district;

    @Schema(description = "活动地址", example = "深圳大学科技楼")
    private String address;

    @Schema(description = "经度", example = "113.123456")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "23.123456")
    private BigDecimal latitude;

    @Schema(description = "最大参与人数（NULL表示不限制）", example = "100")
    private Integer maxParticipants;

    @Schema(description = "当前参与人数", example = "50")
    private Integer currentParticipants;

    @Schema(description = "联系人", example = "张三")
    private String contactPerson;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "活动费用", example = "50.00")
    private BigDecimal fees;

    @Schema(description = "活动标签（逗号分隔）", example = "校友聚会,技术交流")
    private String tags;

    @Schema(description = "是否公开（0-私密，1-公开）", example = "1", allowableValues = {"0", "1"})
    private Integer isPublic;

    @Schema(description = "是否需要审批（0-否，1-是）", example = "0", allowableValues = {"0", "1"})
    private Integer needApproval;

    @Schema(description = "浏览次数", example = "100")
    private Integer viewCount;

    @Schema(description = "活动状态（1-报名中，2-进行中，3-已结束，4-已取消）", example = "1", allowableValues = {"1", "2", "3", "4"})
    private Integer status;
}

