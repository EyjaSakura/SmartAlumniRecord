package com.szu.alumni.component.common.dto.log.response;

import com.szu.alumni.component.common.enums.OperationStatusEnum;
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

    @Schema(description = "功能模块（如：用户管理、活动管理、权限管理）", example = "用户管理", requiredMode = Schema.RequiredMode.REQUIRED)
    private String module;

    @Schema(description = "操作类型（如：新增、删除、修改、导出、登录、审核）", example = "删除", requiredMode = Schema.RequiredMode.REQUIRED)
    private String action;

    @Schema(description = "操作描述（支持SpEL表达式）", example = "删除用户：1001")
    private String description;

    @Schema(description = "操作人ID（0表示系统/匿名）", example = "1")
    private Long operatorId;

    @Schema(description = "操作人姓名/账号", example = "admin")
    private String operatorName;

    @Schema(description = "操作IP地址", example = "192.168.1.100")
    private String operatorIp;

    @Schema(description = "操作地点（通过IP解析）", example = "广东省深圳市")
    private String operatorLocation;

    @Schema(description = "浏览器/设备信息（User-Agent）", example = "Mozilla/5.0...")
    private String userAgent;

    @Schema(description = "设备类型（WEB/MOBILE/TABLET）", example = "WEB")
    private String deviceType;

    @Schema(description = "设备名称（如：Chrome浏览器）", example = "Chrome浏览器")
    private String deviceName;

    @Schema(description = "请求URL", example = "/api/user/delete")
    private String requestUrl;

    @Schema(description = "请求方式（POST/PUT/DELETE/GET）", example = "DELETE")
    private String requestMethod;

    @Schema(description = "操作状态（1-成功，0-失败）", example = "1", allowableValues = {"0", "1"})
    private OperationStatusEnum status;

    @Schema(description = "错误信息（仅失败时记录）")
    private String errorMsg;

    @Schema(description = "耗时（毫秒）", example = "150")
    private Long costTime;

    @Schema(description = "操作时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}

