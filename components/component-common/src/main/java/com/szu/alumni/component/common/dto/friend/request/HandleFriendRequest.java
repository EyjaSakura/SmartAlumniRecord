package com.szu.alumni.component.common.dto.friend.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 14:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HandleFriendRequest {

    @Schema(description = "请求ID")
    private Long requestId;

    @Schema(description = "处理结果", allowableValues = {"ACCEPTED", "REJECTED"})
    private String requestStatus;
}
