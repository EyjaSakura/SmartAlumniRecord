package com.szu.alumni.component.common.dto.friend.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 13:11
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FriendRequestResponse {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "发送方ID")
    private Long senderId;

    @Schema(description = "发送方真实姓名")
    private String senderRealName;

    @Schema(description = "发送方头像")
    private String senderAvatar;

    @Schema(description = "接收方ID")
    private Long receiverId;

    @Schema(description = "请求消息")
    private String message;

    @Schema(description = "请求状态('PENDING' - 待处理,'ACCEPTED' - 已接受,'REJECTED' - 已拒绝,'EXPIRED' - 已过期)")
    private String requestStatus;

    @Schema(description = "请求时间")
    private LocalDateTime createTime;
}
