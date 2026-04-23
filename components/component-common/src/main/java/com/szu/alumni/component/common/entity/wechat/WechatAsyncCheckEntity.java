package com.szu.alumni.component.common.entity.wechat;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("wechat_async_check")
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Schema(description = "微信异步检测实体")
public class WechatAsyncCheckEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "微信异步检测返回的 traceid", example = "69e9e627-7446da3b-23c1be33")
    private String traceId;

    @Schema(description = "业务类型：avatar/comment/post 等", example = "avatar")
    private String bizType;

    @Schema(description = "业务 ID：如 avatar_audit.id / comment.id", example = "1")
    private Long bizId;

    @Schema(description = "0=处理中 1=已完成 2=回调失败", example = "0", allowableValues = {"0", "1", "2"})
    private Integer status;

    @Schema(description = "微信完整回调结果", example = "{\"result\":\"success\"}")
    private String resultJson;
}
