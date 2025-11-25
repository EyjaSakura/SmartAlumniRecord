package com.szu.alumni.component.common.dto.log.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志查询请求DTO
 * 用于分页查询操作日志列表
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作日志查询请求")
public class OperationLogQueryRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前页码（从1开始）
     */
    @Schema(description = "当前页码（从1开始）", example = "1")
    @Builder.Default
    private Long current = 1L;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小", example = "10")
    @Builder.Default
    private Long size = 10L;

    /**
     * 功能模块（模糊查询）
     */
    @Schema(description = "功能模块（模糊查询）", example = "用户管理")
    private String module;

    /**
     * 操作类型（模糊查询）
     */
    @Schema(description = "操作类型（模糊查询）", example = "删除")
    private String action;

    /**
     * 操作人姓名/账号（模糊查询）
     */
    @Schema(description = "操作人姓名/账号（模糊查询）", example = "admin")
    private String operatorName;

    /**
     * 操作人ID
     */
    @Schema(description = "操作人ID", example = "1")
    private Long operatorId;

    /**
     * 操作状态（1-成功，0-失败）
     */
    @Schema(description = "操作状态（1-成功，0-失败）", example = "1", allowableValues = {"0", "1"})
    private Integer status;

    /**
     * 开始时间（操作时间范围查询）
     */
    @Schema(description = "开始时间（操作时间范围查询）", example = "2024-01-01 00:00:00")
    private LocalDateTime startTime;

    /**
     * 结束时间（操作时间范围查询）
     */
    @Schema(description = "结束时间（操作时间范围查询）", example = "2024-12-31 23:59:59")
    private LocalDateTime endTime;
}

