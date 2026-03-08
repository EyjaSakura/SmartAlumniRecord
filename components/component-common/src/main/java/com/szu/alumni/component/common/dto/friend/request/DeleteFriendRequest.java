package com.szu.alumni.component.common.dto.friend.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 15:39
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeleteFriendRequest {

    @Schema(description = "好友ID")
    private Long friendId;
}
