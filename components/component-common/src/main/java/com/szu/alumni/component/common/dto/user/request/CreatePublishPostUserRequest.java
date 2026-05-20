package com.szu.alumni.component.common.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建后台发帖用户请求 DTO
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePublishPostUserRequest implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "昵称", example = "分享达人", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nickname;

    @Schema(description = "头像 URL", example = "https://api.dicebear.com/7.x/avataaars/svg?seed=Felix", requiredMode = Schema.RequiredMode.REQUIRED)
    private String avatar;

    @Schema(description = "个人简介", example = "热爱生活，分享快乐", requiredMode = Schema.RequiredMode.REQUIRED)
    private String bio;
}
