package com.szu.alumni.component.common.dto.member.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "会员信息响应")
public class MemberResponse {

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "个人专属邀请码", example = "INVITE1234567890")
    private String inviteCode;

    @Schema(description = "上级邀请人ID", example = "0")
    private Long inviterId;

    @Schema(description = "上级邀请人姓名", example = "张三")
    private String inviterName;

    @Schema(description = "直接邀请有效用户数量", example = "5")
    private Integer inviteNum;

    @Schema(description = "会员等级", example = "3")
    private Integer memberLevel;

    @Schema(description = "会员等级名称", example = "初始会员")
    private String memberLevelName;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}