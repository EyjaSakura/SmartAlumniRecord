package com.szu.alumni.component.cache.template;

import com.szu.alumni.component.cache.utils.RedisClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存双删模板
 * 解决缓存与数据库一致性问题，采用延迟双删策略
 * <p>
 * 执行流程：
 * 1. 删除缓存（同步）
 * 2. 更新数据库（同步）
 * 3. 延迟后再次删除缓存（异步）
 * <p>
 * 适用场景：
 * - 高并发写操作
 * - 缓存与数据库一致性要求较高的场景
 * <p>
 * 原理说明：
 * 延迟双删解决的是主从延迟导致的缓存不一致问题。
 * 第一次删除：清除旧缓存
 * 更新数据库：更新主库
 * 第二次删除：等待主从同步后，清除可能被从库旧数据重新加载的缓存
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheDoubleDeleteTemplate {

    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 默认延迟删除时间（毫秒）
     * 根据业务场景调整，一般设置为主从同步延迟时间 + 读数据业务逻辑执行时间
     */
    private static final long DEFAULT_DELAY_TIME = 500L;

    public <T> void asyncDelayDelete(Supplier<T> deleteCacheTask, Supplier<T> updateDbTask) {
        // 第一次删除缓存
        deleteCacheTask.get();
        // 执行数据库更新操作TODO
        updateDbTask.get();
        try {
            cacheAsyncHelper.delayExecute(deleteCacheTask::get, DEFAULT_DELAY_TIME);
        } catch (Exception e) {
            log.error("缓存双删-延迟删除失败", e);
        }
    }
}

