package com.szu.alumni.component.common.entity.auth;

import com.baomidou.mybatisplus.annotation.*;
import com.szu.alumni.component.common.entity.BaseEntity;
import com.szu.alumni.component.common.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;
import java.io.Serial;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "tb_auth_request", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(description = "认证请求明细实体")
public class AuthRequestEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "发起认证的用户ID")
    private Long userId;

    @Schema(description = "请求状态：PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝",
            example = "PENDING",
            allowableValues = {"PENDING", "APPROVED", "REJECTED"})
    private String status;

    @Schema(description = "认证身份 1-学生，2-教师，3-校友",
            example = "1",
            allowableValues = {"1", "2", "3"})
    private Integer identity;

    @Schema(description = "上传的认证信息（各种图片，以列表形式存储url）")
    @TableField(value = "info", typeHandler = StringListTypeHandler.class)
    private List<String> info;

    @Schema(description = "邀请码（可选）")
    private String inviteCode;

    @Schema(description = "审核管理员ID")
    private Long reviewerId;

    @Schema(description = "拒绝原因（status为REJECTED时必填）", example = "证件不清晰")
    private String rejectReason;

    @Schema(description = "审核时间")
    private LocalDateTime reviewedTime;
}
