package com.szu.alumni.component.repository.dao.log.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.log.request.OperationLogQueryRequest;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.repository.dao.log.OperationLogDao;
import com.szu.alumni.component.repository.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

/**
 * 操作日志Dao实现类
 * 提供操作日志数据的数据库访问实现
 *
 * @author SmartAlumniRecord
 */
@Service
public class OperationLogDaoImpl extends ServiceImpl<OperationLogMapper, OperationLogEntity> implements OperationLogDao {

    /**
     * 分页查询操作日志
     * 支持按模块、操作类型、操作人、状态、时间范围等条件查询
     *
     * @param request 查询请求参数
     * @return 分页结果
     */
    @Override
    public Page<OperationLogEntity> selectOperationLogPages(OperationLogQueryRequest request) {
        // 构建分页对象
        Page<OperationLogEntity> page = new Page<>(
                request.getCurrent() != null ? request.getCurrent() : 1L,
                request.getSize() != null ? request.getSize() : 10L
        );

        // 使用 lambdaQuery 构建查询条件并执行分页查询
        return lambdaQuery()
                // 功能模块模糊查询
                .like(StrUtil.isNotBlank(request.getModule()), OperationLogEntity::getModule, request.getModule())
                // 操作类型模糊查询
                .like(StrUtil.isNotBlank(request.getAction()), OperationLogEntity::getAction, request.getAction())
                // 操作人姓名/账号模糊查询
                .like(StrUtil.isNotBlank(request.getOperatorName()), OperationLogEntity::getOperatorName, request.getOperatorName())
                // 操作人ID精确查询
                .eq(request.getOperatorId() != null, OperationLogEntity::getOperatorId, request.getOperatorId())
                // 操作状态查询
                .eq(request.getStatus() != null, OperationLogEntity::getStatus, request.getStatus())
                // 开始时间范围查询
                .ge(request.getStartTime() != null, OperationLogEntity::getCreateTime, request.getStartTime())
                // 结束时间范围查询
                .le(request.getEndTime() != null, OperationLogEntity::getCreateTime, request.getEndTime())
                // 按创建时间倒序排列（最新的在前）
                .orderByDesc(OperationLogEntity::getCreateTime)
                // 执行分页查询
                .page(page);
    }
}

