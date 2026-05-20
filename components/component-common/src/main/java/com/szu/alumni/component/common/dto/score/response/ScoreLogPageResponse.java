package com.szu.alumni.component.common.dto.score.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分流水分页响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreLogPageResponse implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "流水主键 ID", example = "1")
    private Long id;

    @Schema(description = "用户 ID", example = "1")
    private Long userId;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "关联行为标识", example = "post")
    private String actionCode;

    @Schema(description = "变动积分", example = "10")
    private Integer changeScore;

    @Schema(description = "变动后剩余可用积分", example = "100")
    private Integer afterScore;

    @Schema(description = "关联业务 ID", example = "0")
    private Long relationId;

    @Schema(description = "流水类型：1 系统奖励 2 积分消耗 3 后台人工操作", example = "1")
    private Integer logType;

    @Schema(description = "流水备注", example = "发帖奖励积分")
    private String remark;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}
