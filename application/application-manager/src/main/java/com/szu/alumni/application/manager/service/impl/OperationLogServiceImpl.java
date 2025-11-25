package com.szu.alumni.application.manager.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.OperationLogService;
import com.szu.alumni.component.common.dto.log.request.OperationLogQueryRequest;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.log.response.OperationLogVO;
import com.szu.alumni.component.repository.dao.log.OperationLogDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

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
    public PageResult<OperationLogVO> getOperationLogPages(OperationLogQueryRequest request) {
        // 调用 DAO 层进行分页查询
        Page<OperationLogEntity> resultPage = operationLogDao.selectOperationLogPages(request);
        
        // 将 Entity 转换为 VO
        List<OperationLogVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        // 构造返回结果
        return new PageResult<>(
                voList,
                resultPage.getTotal(),
                resultPage.getCurrent(),
                resultPage.getSize()
        );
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

    /**
     * 将操作日志实体转换为 VO
     * 只包含需要展示给前端的字段
     *
     * @param entity 操作日志实体
     * @return 操作日志 VO
     */
    private OperationLogVO convertToVO(OperationLogEntity entity) {
        return OperationLogVO.builder()
                .id(entity.getId())
                .module(entity.getModule())
                .action(entity.getAction())
                .description(entity.getDescription())
                .operatorId(entity.getOperatorId())
                .operatorName(entity.getOperatorName())
                .operatorIp(entity.getOperatorIp())
                .operatorLocation(entity.getOperatorLocation())
                .deviceType(entity.getDeviceType())
                .requestUrl(entity.getRequestUrl())
                .requestMethod(entity.getRequestMethod())
                .status(entity.getStatus())
                .errorMsg(entity.getErrorMsg())
                .costTime(entity.getCostTime())
                .createTime(entity.getCreateTime())
                .build();
    }
}

