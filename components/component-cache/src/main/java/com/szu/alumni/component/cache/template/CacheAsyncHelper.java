package com.szu.alumni.component.cache.template;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存异步助手类
 * 专门处理异步任务，避免在同一个类中调用 @Async 方法导致代理失效
 * <p>
 * 提供统一的异步任务执行能力，包括：
 * 1. 缓存双删的延迟执行
 * 2. 操作日志的异步保存
 * 3. 其他需要异步执行的通用任务
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class CacheAsyncHelper {

    /**
     * 异步延迟执行任务
     * 使用 cacheAsyncExecutor 线程池执行
     *
     * @param task        需要延迟执行的任务
     * @param delayMillis 延迟时间（毫秒）
     */
    @Async("cacheAsyncExecutor")
    public void delayExecute(Runnable task, long delayMillis) {
        try {
            // 延迟指定时间
            TimeUnit.MILLISECONDS.sleep(delayMillis);
            // 执行任务
            task.run();
            log.debug("缓存异步任务执行成功, 延迟={}ms, 线程={}", 
                    delayMillis, Thread.currentThread().getName());
        } catch (InterruptedException e) {
            // 恢复中断状态
            Thread.currentThread().interrupt();
            log.error("缓存异步任务被中断, 延迟={}ms", delayMillis, e);
        } catch (Exception e) {
            log.error("缓存异步任务执行失败, 延迟={}ms", delayMillis, e);
        }
    }

    /**
     * 异步执行任务（无延迟）
     * 使用 cacheAsyncExecutor 线程池执行
     *
     * @param task 需要异步执行的任务
     */
    @Async("cacheAsyncExecutor")
    public void execute(Runnable task) {
        try {
            // 执行任务
            task.run();
            log.debug("异步任务执行成功, 线程={}", Thread.currentThread().getName());
        } catch (Exception e) {
            log.error("异步任务执行失败", e);
        }
    }

    /**
     * 异步执行任务并返回结果
     * 使用 cacheAsyncExecutor 线程池执行
     *
     * @param supplier 需要异步执行的任务（返回结果）
     * @param <T>      返回类型
     * @return 任务执行结果（注意：由于是异步执行，此方法返回null，结果需要通过回调或其他方式获取）
     */
    @Async("cacheAsyncExecutor")
    public <T> void executeWithResult(Supplier<T> supplier) {
        try {
            // 执行任务并获取结果
            T result = supplier.get();
            log.debug("异步任务执行成功, 线程={}, 结果={}", 
                    Thread.currentThread().getName(), result);
        } catch (Exception e) {
            log.error("异步任务执行失败", e);
        }
    }

    /**
     * 异步保存操作日志
     * 使用 logExecutor 线程池执行，专门用于日志写入
     *
     * @param logTask 日志保存任务
     */
    @Async("logExecutor")
    public void saveLog(Runnable logTask) {
        try {
            // 执行日志保存任务
            logTask.run();
            log.debug("操作日志异步保存成功, 线程={}", Thread.currentThread().getName());
        } catch (Exception e) {
            // 日志记录失败不应该影响主业务流程，只记录错误日志
            log.error("操作日志异步保存失败", e);
        }
    }
}

