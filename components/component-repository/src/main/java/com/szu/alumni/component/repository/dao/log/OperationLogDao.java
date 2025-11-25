package com.szu.alumni.component.repository.dao.log;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.log.request.OperationLogQueryRequest;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;

/**
 * 操作日志表的数据库访问接口
 *
 * @author SmartAlumniRecord
 */
public interface OperationLogDao extends IService<OperationLogEntity> {

    /**
     * 分页查询操作日志
     * 支持按模块、操作类型、操作人、状态、时间范围等条件查询
     *
     * @param request 查询请求参数
     * @return 分页结果
     */
    Page<OperationLogEntity> selectOperationLogPages(OperationLogQueryRequest request);
}

