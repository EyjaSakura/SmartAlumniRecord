package com.szu.alumni.component.cache.template;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 缓存异步助手类
 * 专门处理异步任务，避免在同一个类中调用 @Async 方法导致代理失效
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
}

