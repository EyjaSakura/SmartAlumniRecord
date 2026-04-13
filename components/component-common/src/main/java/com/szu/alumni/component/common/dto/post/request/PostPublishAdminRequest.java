package com.szu.alumni.component.common.dto.post.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;

/**
 * 管理员发布帖子请求
 * 支持为特定用户代发帖子
 *
 * @author SmartAlumniRecord
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "管理员发布帖子请求")
public class PostPublishAdminRequest extends PostPublishRequest{

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "特定用户id", example = "1")
    private Long userId;

}
