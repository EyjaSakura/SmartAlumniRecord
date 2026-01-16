package com.szu.alumni.component.common.dto.friend.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 13:39
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupedFriendsResponse {

    @Schema(description = "首字母")
    private String letter;

    @Schema(description = "该字母下的好友列表")
    private List<FriendResponse> friends;
}
