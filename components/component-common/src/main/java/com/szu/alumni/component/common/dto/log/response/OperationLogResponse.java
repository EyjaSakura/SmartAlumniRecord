package com.szu.alumni.component.common.dto.log.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志视图对象
 * 用于分页查询时返回操作日志信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作日志视图对象")
public class OperationLogResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "功能模块（如：用户管理、活动管理、权限管理）", example = "用户管理")
    private String module;

    @Schema(description = "操作类型（如：新增、删除、修改、导出、登录、审核）", example = "删除")
    private String action;

    @Schema(description = "操作描述（支持SpEL表达式）", example = "删除用户：1001")
    private String description;

    @Schema(description = "操作人ID（0表示系统/匿名）", example = "1")
    private Long operatorId;

    @Schema(description = "操作人姓名/账号", example = "admin")
    private String operatorName;

    @Schema(description = "操作时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}

