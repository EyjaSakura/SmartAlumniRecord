package com.szu.alumni.component.common.dto.profile.response;

import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.entity.user.UserAvatarAuditEntity;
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
 * @create 2025/12/3 19:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProfileResponse {

    @Schema(description = "用户信息")
    private UserInfoResponse userInfo;

    @Schema(description = "用户头像审核信息")
    private UserAvatarAuditEntity avatarAudit;

    @Schema(description = "校友档案信息")
    private List<AlumniPageResponse> alumniInfos;

}
