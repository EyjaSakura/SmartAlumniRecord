package com.szu.alumni.component.common.entity.auth;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 10:49
 */
import com.baomidou.mybatisplus.annotation.*;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_auth")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(description = "用户认证实体")
public class UserAuthEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "认证状态：UNVERIFIED-未认证, PENDING-待审核, VERIFIED-已认证",
            example = "UNVERIFIED",
            allowableValues = {"UNVERIFIED", "PENDING", "VERIFIED"})
    private String authStatus;

    @Schema(description = "累计发起认证次数（包括被拒绝后重新发起）", example = "0")
    private Integer attemptCount;

    @Schema(description = "允许的最大认证次数，默认3次", example = "3")
    private Integer maxAttempts;

    @Schema(description = "当前进行中的认证请求ID（状态为PENDING时有效）0 表示无正在处理的认证请求")
    private Long currentRequestId;

    @Schema(description = "认证通过时间")
    private LocalDateTime verifiedTime;
}
