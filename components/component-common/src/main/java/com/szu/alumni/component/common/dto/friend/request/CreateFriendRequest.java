package com.szu.alumni.component.common.dto.friend.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 14:24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateFriendRequest {

    @Schema(description = "接收方ID")
    private Long receiverId;

    @Schema(description = "请求消息")
    private String message;
}
