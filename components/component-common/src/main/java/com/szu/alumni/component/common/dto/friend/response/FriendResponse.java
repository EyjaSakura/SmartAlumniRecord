package com.szu.alumni.component.common.dto.friend.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 13:33
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FriendResponse {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户真实姓名")
    private String realName;

    @Schema(description = "用户头像")
    private String avatar;
}
