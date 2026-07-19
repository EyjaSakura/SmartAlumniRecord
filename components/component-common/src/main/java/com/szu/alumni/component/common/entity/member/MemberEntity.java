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
@TableName(value = "tb_member")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(description = "会员信息实体")
public class MemberEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户唯一ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "个人专属邀请码，唯一", example = "INVITE1234567890", requiredMode = Schema.RequiredMode.REQUIRED)
    private String inviteCode;

    @Schema(description = "上级邀请人user_id，0代表无上级", example = "0")
    private Long inviterId;

    @Schema(description = "直接邀请有效用户数量", example = "0")
    private Integer inviteNum;

    @Schema(description = "会员等级 无0 初始3，青铜5，白银10，黄金20", example = "3", allowableValues = {"0", "3", "5", "10", "20"})
    private Integer memberLevel;
}