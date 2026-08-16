package com.szu.alumni.component.common.dto.friend.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发起方撤销好友申请请求
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CancelFriendRequest {

    @Schema(description = "好友申请ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long requestId;
}
