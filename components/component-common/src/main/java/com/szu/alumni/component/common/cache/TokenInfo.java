package com.szu.alumni.component.common.cache;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Token信息实体")
public class TokenInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "Token字符串")
    private String token;

    @Schema(description = "设备ID")
    private String deviceId;

    @Schema(description = "设备类型", example = "WEB", allowableValues = {"WEB", "MOBILE", "TABLET"})
    private String deviceType;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "登录时间（时间戳，毫秒）")
    private Long loginTime;

    @Schema(description = "最后访问时间（时间戳，毫秒）")
    private Long lastAccessTime;

    @Schema(description = "登录IP地址")
    private String ip;

    @Schema(description = "用户代理信息")
    private String userAgent;
}

