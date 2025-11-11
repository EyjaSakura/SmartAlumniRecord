package com.szu.alumni.component.cache.template;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存双删模板
 * 解决缓存与数据库一致性问题，采用延迟双删策略
 * <p>
 * 执行流程：
 * 1. 删除缓存
 * 2. 更新数据库
 * 3. 延迟后再次删除缓存（异步）
 * <p>
 * 适用场景：
 * - 高并发写操作
 * - 缓存与数据库一致性要求较高的场景
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheDoubleDeleteTemplate {

    /**
     * 默认延迟删除时间（毫秒）
     * 根据业务场景调整，一般设置为主从同步延迟时间 + 读数据业务逻辑执行时间
     */
    private static final long DEFAULT_DELAY_TIME = 300L;

    /**
     * 异步延迟缓存双闪模板
     */
    @Async
    public <T> void asyncDelayDelete(Supplier<T> deleteCacheTask) {
        // 第一次删除缓存
        deleteCacheTask.get();
        // 执行数据库更新操作TODO
        // 延迟指定时间后删除
        try {
            TimeUnit.MILLISECONDS.sleep(DEFAULT_DELAY_TIME);
            deleteCacheTask.get();
        } catch (InterruptedException e) {
            log.error("缓存双删-延迟删除失败", e);
        }
    }

}

