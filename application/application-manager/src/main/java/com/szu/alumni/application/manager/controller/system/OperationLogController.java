package com.szu.alumni.application.manager.controller.system;

import com.szu.alumni.application.manager.service.system.OperationLogService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.log.request.OperationLogQueryRequest;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.log.response.OperationLogResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志管理控制器
 * 提供操作日志查询等管理接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/manager/operation-log")
@RequiredArgsConstructor
@RequirePermission("operation-log")
@Tag(name = "操作日志管理", description = "操作日志管理相关接口")
public class OperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     * 支持按模块、操作类型、操作人、状态、时间范围等条件查询
     *
     * @param request 查询请求参数
     * @return 分页结果
     */
    @PostMapping("/pages")
    @Operation(summary = "分页查询操作日志", description = "[operation-log:page] 分页查询操作日志，支持多条件筛选")
    @RequirePermission("operation-log:page")
    public Result<PageResult<OperationLogResponse>> getOperationLogPages(
            @Valid @RequestBody OperationLogQueryRequest request) {
        log.info("分页查询操作日志：current={}, size={}, module={}, action={}, operatorName={}, status={}",
                request.getCurrent(), request.getSize(), request.getModule(), 
                request.getAction(), request.getOperatorName(), request.getStatus());
        // 调用服务层查询日志
        PageResult<OperationLogResponse> result = operationLogService.getOperationLogPages(request);
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 根据ID获取操作日志详情
     *
     * @param id 日志ID
     * @return 操作日志详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取操作日志详情", description = "[operation-log:detail] 根据ID获取操作日志详情")
    @RequirePermission("operation-log:detail")
    public Result<OperationLogEntity> getOperationLogById(
            @Parameter(description = "日志ID", required = true, example = "1")
            @PathVariable("id") Long id) {
        log.info("获取操作日志详情：id={}", id);
        // 调用服务层查询日志详情
        OperationLogEntity logEntity = operationLogService.getOperationLogById(id);
        // 返回成功响应
        return Result.success(logEntity);
    }
}

