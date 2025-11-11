package com.szu.alumni.component.cache.template;

import com.szu.alumni.component.cache.utils.RedisClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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

    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 默认延迟删除时间（毫秒）
     * 根据业务场景调整，一般设置为主从同步延迟时间 + 读数据业务逻辑执行时间
     */
    private static final long DEFAULT_DELAY_TIME = 500L;

    /**
     * 执行缓存双删（带返回值）
     *
     * @param cacheKey      缓存键
     * @param dbUpdateTask  数据库更新任务
     * @param <T>           返回值类型
     * @return 数据库更新结果
     */
    public <T> T executeWithDoubleDelete(String cacheKey, Supplier<T> dbUpdateTask) {
        return executeWithDoubleDelete(cacheKey, dbUpdateTask, DEFAULT_DELAY_TIME);
    }

    /**
     * 执行缓存双删（带返回值，自定义延迟时间）
     *
     * @param cacheKey      缓存键
     * @param dbUpdateTask  数据库更新任务
     * @param delayMillis   延迟删除时间（毫秒）
     * @param <T>           返回值类型
     * @return 数据库更新结果
     */
    public <T> T executeWithDoubleDelete(String cacheKey, Supplier<T> dbUpdateTask, long delayMillis) {
        // 第一次删除缓存（同步）
        try {
            redisClient.delete(cacheKey);
            log.debug("缓存双删-第一次删除: key={}", cacheKey);
        } catch (Exception e) {
            log.error("缓存双删-第一次删除失败: key={}", cacheKey, e);
        }

        // 执行数据库更新操作（同步）
        T result = dbUpdateTask.get();

        // 异步延迟删除缓存（第二次删除）
        cacheAsyncHelper.delayExecute(() -> {
            try {
                redisClient.delete(cacheKey);
                log.debug("缓存双删-第二次删除成功: key={}", cacheKey);
            } catch (Exception e) {
                log.error("缓存双删-第二次删除失败: key={}", cacheKey, e);
            }
        }, delayMillis);

        return result;
    }

    /**
     * 执行缓存双删（无返回值）
     *
     * @param cacheKey      缓存键
     * @param dbUpdateTask  数据库更新任务
     */
    public void executeWithDoubleDelete(String cacheKey, Runnable dbUpdateTask) {
        executeWithDoubleDelete(cacheKey, dbUpdateTask, DEFAULT_DELAY_TIME);
    }

    /**
     * 执行缓存双删（无返回值，自定义延迟时间）
     *
     * @param cacheKey      缓存键
     * @param dbUpdateTask  数据库更新任务
     * @param delayMillis   延迟删除时间（毫秒）
     */
    public void executeWithDoubleDelete(String cacheKey, Runnable dbUpdateTask, long delayMillis) {
        // 第一次删除缓存（同步）
        try {
            redisClient.delete(cacheKey);
            log.debug("缓存双删-第一次删除: key={}", cacheKey);
        } catch (Exception e) {
            log.error("缓存双删-第一次删除失败: key={}", cacheKey, e);
        }

        // 执行数据库更新操作（同步）
        dbUpdateTask.run();

        // 异步延迟删除缓存（第二次删除）
        cacheAsyncHelper.delayExecute(() -> {
            try {
                redisClient.delete(cacheKey);
                log.debug("缓存双删-第二次删除成功: key={}", cacheKey);
            } catch (Exception e) {
                log.error("缓存双删-第二次删除失败: key={}", cacheKey, e);
            }
        }, delayMillis);
    }

    /**
     * 根据前缀执行缓存双删（带返回值）
     *
     * @param cacheKeyPrefix 缓存键前缀
     * @param dbUpdateTask   数据库更新任务
     * @param <T>            返回值类型
     * @return 数据库更新结果
     */
    public <T> T executeWithDoubleDeleteByPrefix(String cacheKeyPrefix, Supplier<T> dbUpdateTask) {
        return executeWithDoubleDeleteByPrefix(cacheKeyPrefix, dbUpdateTask, DEFAULT_DELAY_TIME);
    }

    /**
     * 根据前缀执行缓存双删（带返回值，自定义延迟时间）
     *
     * @param cacheKeyPrefix 缓存键前缀
     * @param dbUpdateTask   数据库更新任务
     * @param delayMillis    延迟删除时间（毫秒）
     * @param <T>            返回值类型
     * @return 数据库更新结果
     */
    public <T> T executeWithDoubleDeleteByPrefix(String cacheKeyPrefix, Supplier<T> dbUpdateTask, long delayMillis) {
        // 第一次删除缓存（根据前缀，同步）
        try {
            Long deleteCount = redisClient.deleteByPrefix(cacheKeyPrefix);
            log.debug("缓存双删-第一次删除(前缀): prefix={}, 删除数量={}", cacheKeyPrefix, deleteCount);
        } catch (Exception e) {
            log.error("缓存双删-第一次删除失败(前缀): prefix={}", cacheKeyPrefix, e);
        }

        // 执行数据库更新操作（同步）
        T result = dbUpdateTask.get();

        // 异步延迟删除缓存（第二次删除，根据前缀）
        cacheAsyncHelper.delayExecute(() -> {
            try {
                Long deleteCount = redisClient.deleteByPrefix(cacheKeyPrefix);
                log.debug("缓存双删-第二次删除成功(前缀): prefix={}, 删除数量={}", cacheKeyPrefix, deleteCount);
            } catch (Exception e) {
                log.error("缓存双删-第二次删除失败(前缀): prefix={}", cacheKeyPrefix, e);
            }
        }, delayMillis);

        return result;
    }

    /**
     * 根据前缀执行缓存双删（无返回值）
     *
     * @param cacheKeyPrefix 缓存键前缀
     * @param dbUpdateTask   数据库更新任务
     */
    public void executeWithDoubleDeleteByPrefix(String cacheKeyPrefix, Runnable dbUpdateTask) {
        executeWithDoubleDeleteByPrefix(cacheKeyPrefix, dbUpdateTask, DEFAULT_DELAY_TIME);
    }

    /**
     * 根据前缀执行缓存双删（无返回值，自定义延迟时间）
     *
     * @param cacheKeyPrefix 缓存键前缀
     * @param dbUpdateTask   数据库更新任务
     * @param delayMillis    延迟删除时间（毫秒）
     */
    public void executeWithDoubleDeleteByPrefix(String cacheKeyPrefix, Runnable dbUpdateTask, long delayMillis) {
        // 第一次删除缓存（根据前缀，同步）
        try {
            Long deleteCount = redisClient.deleteByPrefix(cacheKeyPrefix);
            log.debug("缓存双删-第一次删除(前缀): prefix={}, 删除数量={}", cacheKeyPrefix, deleteCount);
        } catch (Exception e) {
            log.error("缓存双删-第一次删除失败(前缀): prefix={}", cacheKeyPrefix, e);
        }

        // 执行数据库更新操作（同步）
        dbUpdateTask.run();

        // 异步延迟删除缓存（第二次删除，根据前缀）
        cacheAsyncHelper.delayExecute(() -> {
            try {
                Long deleteCount = redisClient.deleteByPrefix(cacheKeyPrefix);
                log.debug("缓存双删-第二次删除成功(前缀): prefix={}, 删除数量={}", cacheKeyPrefix, deleteCount);
            } catch (Exception e) {
                log.error("缓存双删-第二次删除失败(前缀): prefix={}", cacheKeyPrefix, e);
            }
        }, delayMillis);
    }
}

