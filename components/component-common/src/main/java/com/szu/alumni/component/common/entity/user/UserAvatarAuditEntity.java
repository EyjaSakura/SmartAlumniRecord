package com.szu.alumni.component.common.entity.user;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_avatar_audit")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(description = "用户头像审核实体")
public class UserAvatarAuditEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "用户 id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "待审核的新头像地址", example = "https://example.com/avatar/temp.jpg")
    private String tempAvatar;

    @Schema(description = "状态（0 - 审核中 1 - 通过 2 - 违规）", example = "0", allowableValues = {"0", "1", "2"})
    private Integer status;

    @Schema(description = "微信安全识别任务id", example = "69e9e627-7446da3b-23c1be33")
    private String traceId;

    @Schema(description = "违规状态下 用户是否关闭提示 0 否 1 是", example = "0", allowableValues = {"0", "1"})
    private Integer closed;

    @Schema(description = "审核时间", example = "2024-01-01 12:00:00")
    private LocalDateTime auditTime;
}
