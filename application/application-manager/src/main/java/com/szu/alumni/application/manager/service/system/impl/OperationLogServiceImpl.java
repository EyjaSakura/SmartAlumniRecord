package com.szu.alumni.application.manager.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.system.OperationLogService;
import com.szu.alumni.component.common.dto.log.request.OperationLogQueryRequest;
import com.szu.alumni.component.common.dto.log.response.OperationLogResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.repository.dao.log.OperationLogDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志服务实现类
 * 提供操作日志查询等管理功能
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogDao operationLogDao;

    /**
     * 分页查询操作日志
     * 支持按模块、操作类型、操作人、状态、时间范围等条件查询
     *
     * @param request 查询请求参数
     * @return 分页结果
     */
    @Override
    public PageResult<OperationLogResponse> getOperationLogPages(OperationLogQueryRequest request) {
        // 调用 DAO 层进行分页查询
        Page<OperationLogEntity> resultPage = operationLogDao.selectOperationLogPages(request);

        // 将 Entity 转换为 VO
        List<OperationLogResponse> operationLogResponses = BeanUtil.copyToList(resultPage.getRecords(), OperationLogResponse.class);

        // 构造返回结果
        return new PageResult<>(operationLogResponses, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    /**
     * 根据ID获取操作日志详情
     *
     * @param id 日志ID
     * @return 操作日志实体
     */
    @Override
    public OperationLogEntity getOperationLogById(Long id) {
        // 调用 DAO 层根据ID查询日志
        OperationLogEntity logEntity = operationLogDao.getById(id);
        // 验证日志是否存在
        AssertUtil.notNull(logEntity, "操作日志不存在");
        return logEntity;
    }
}

