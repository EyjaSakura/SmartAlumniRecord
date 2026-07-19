package com.szu.alumni.component.common.entity.member;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "tb_invite_record")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(description = "邀请明细记录实体")
public class InviteRecordEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "邀请人用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long inviterUserId;

    @Schema(description = "被邀请人用户ID", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long inviteeUserId;

    @Schema(description = "认证时填写的邀请码", example = "INVITE1234567890", requiredMode = Schema.RequiredMode.REQUIRED)
    private String useInviteCode;
}