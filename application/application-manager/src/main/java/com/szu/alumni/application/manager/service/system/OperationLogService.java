package com.szu.alumni.application.manager.service.system;

import com.szu.alumni.component.common.dto.log.request.OperationLogQueryRequest;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.log.response.OperationLogResponse;

/**
 * 操作日志服务接口
 * 提供操作日志查询等管理功能
 * 
 * @author SmartAlumniRecord
 */
public interface OperationLogService {

    /**
     * 分页查询操作日志
     * 支持按模块、操作类型、操作人、状态、时间范围等条件查询
     *
     * @param request 查询请求参数
     * @return 分页结果
     */
    PageResult<OperationLogResponse> getOperationLogPages(OperationLogQueryRequest request);

    /**
     * 根据ID获取操作日志详情
     *
     * @param id 日志ID
     * @return 操作日志实体
     */
    OperationLogEntity getOperationLogById(Long id);
}

