package com.szu.alumni.component.common.dto.score.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分流水分页请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScoreLogPagesRequest implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页码", example = "1")
    private Integer current;

    @Schema(description = "每页大小", example = "10")
    private Integer size;

    @Schema(description = "用户ID 第一优先级 从用户积分明细跳转使用", example = "1")
    private Long userId;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "行为标识", example = "post")
    private String actionCode;

    @Schema(description = "流水类型：1 系统奖励 2 积分消耗 3 后台人工操作", example = "1")
    private Integer logType;

    @Schema(description = "开始时间", example = "2024-01-01 00:00:00")
    private LocalDateTime startTime;

    @Schema(description = "结束时间", example = "2024-12-31 23:59:59")
    private LocalDateTime endTime;
}
