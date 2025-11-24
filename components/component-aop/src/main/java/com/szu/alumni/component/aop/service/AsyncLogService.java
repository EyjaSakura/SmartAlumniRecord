package com.szu.alumni.component.aop.service;

import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.repository.dao.log.OperationLogDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 异步日志服务
 * 负责异步保存操作日志到数据库，避免阻塞主业务流程
 * <p>
 * 使用 CacheAsyncHelper 的异步能力，统一管理异步任务
 * <p>
 * 注意：日志记录失败不应该影响主业务，所以这里只记录错误日志，不抛出异常
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncLogService {

    private final OperationLogDao operationLogDao;
    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 异步保存操作日志
     * 使用 CacheAsyncHelper 的异步能力，日志写入失败不影响主业务
     *
     * @param operationLog 操作日志实体
     */
    public void saveLog(OperationLogEntity operationLog) {
        // 使用 CacheAsyncHelper 异步保存日志
        cacheAsyncHelper.saveLog(() -> {
            try {
                // 异步保存日志到数据库
                boolean success = operationLogDao.save(operationLog);
                if (success) {
                    log.debug("操作日志保存成功: module={}, action={}, operator={}", 
                            operationLog.getModule(), operationLog.getAction(), operationLog.getOperatorName());
                } else {
                    log.warn("操作日志保存失败: module={}, action={}", 
                            operationLog.getModule(), operationLog.getAction());
                }
            } catch (Exception e) {
                // 日志记录失败不应该影响主业务流程，只记录错误日志
                log.error("操作日志保存异常: module={}, action={}, error={}", 
                        operationLog.getModule(), operationLog.getAction(), e.getMessage(), e);
            }
        });
    }
}

