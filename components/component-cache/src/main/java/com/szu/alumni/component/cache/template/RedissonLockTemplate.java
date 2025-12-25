package com.szu.alumni.component.cache.template;

import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redisson 分布式锁工具类
 * 封装分布式锁的获取、释放、自动释放等操作，简化业务代码
 */
@Component
@RequiredArgsConstructor
public class RedissonLockTemplate {

    private final RedissonClient redissonClient;

    /**
     * 获取锁并执行任务（自动释放锁）
     *
     * @param lockKey   锁的 key
     * @param task      需要执行的任务
     * @param <T>       任务返回值类型
     * @return 任务执行结果
     */
    public <T> T executeWithLock(String lockKey, Supplier<T> task) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 加锁（默认30秒超时，防止死锁，实际会自动续期）
            lock.lock();
            // 执行任务
            return task.get();
        } finally {
            // 确保锁释放（只有持有锁的线程才能释放）
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 获取锁并执行无返回值任务（自动释放锁）
     *
     * @param lockKey 锁的 key
     * @param task    需要执行的任务（无返回值）
     */
    public void executeWithLock(String lockKey, Runnable task) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock();
            task.run();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 带超时时间的锁（获取锁后，超过超时时间自动释放，不续期）
     *
     * @param lockKey    锁的 key
     * @param leaseTime  锁持有时间（超时后自动释放）
     * @param timeUnit   时间单位
     * @param task       任务
     * @param <T>        返回值类型
     * @return 任务结果
     */
    public <T> T executeWithLock(String lockKey, long leaseTime, TimeUnit timeUnit, Supplier<T> task) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(leaseTime, timeUnit);
            return task.get();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 尝试获取锁（在指定时间内获取锁，超时未获取则放弃）
     *
     * @param lockKey     锁的 key
     * @param waitTime    最大等待时间（获取锁的超时时间）
     * @param task        获取锁成功后执行的任务
     * @param <T>         返回值类型
     * @return 任务结果（若未获取到锁，返回 null）
     */
    public <T> T tryExecuteWithLock(long waitTime, String lockKey, Supplier<T> task) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，最多等待 waitTime 秒
            boolean isLocked = lock.tryLock(waitTime, TimeUnit.SECONDS);
            if (isLocked) {
                return task.get();
            }
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取分布式锁被中断", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 尝试获取锁（默认30秒超时，防止死锁，实际会自动续期）
     * @param lockKey 锁的 key
     * @param sleepTime 获取锁失败时等待的时间
     * @param task 获取锁成功后执行的任务
     * @param defaultTask 获取锁失败时执行的任务
     * @return 任务结果
     * @param <T> 返回值类型
     */
    public <T> T tryExecuteWithLock(String lockKey, long sleepTime, Supplier<T> task, Supplier<T> defaultTask) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁
            boolean isLocked = lock.tryLock();
            if (isLocked) {
                // 获取锁成功
                return task.get();
            } else {
                // 获取锁失败
                Thread.sleep(sleepTime);
                return defaultTask.get();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取分布式锁被中断", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 尝试获取锁（无返回值任务）
     *
     * @param lockKey    锁的 key
     * @param waitTime   最大等待时间
     * @param leaseTime  锁持有时间
     * @param timeUnit   时间单位
     * @param task       任务
     * @return 是否执行了任务（true：获取锁成功并执行，false：未获取到锁）
     */
    public boolean tryExecuteWithLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit, Runnable task) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean isLocked = lock.tryLock(waitTime, leaseTime, timeUnit);
            if (isLocked) {
                task.run();
                return true;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取分布式锁被中断", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return false;
    }

    /**
     * 尝试获取锁并执行任务（带等待时间 + 自动续期）
     * 使用 Redisson 的 WatchDog 机制自动续期，防止任务执行时间过长导致锁被释放
     * 
     * 适用场景：
     * - 任务执行时间不确定，可能超过预设时间
     * - 需要等待一段时间获取锁，但不希望指定固定的持有时间
     * 
     * @param lockKey    锁的 key
     * @param waitTime   最大等待时间（获取锁的超时时间）
     * @param timeUnit   时间单位
     * @param task       需要执行的任务
     * @param <T>        返回值类型
     * @return 任务执行结果（若未获取到锁，返回 null）
     */
    public <T> T tryExecuteWithLockAndWatchdog(String lockKey, long waitTime, TimeUnit timeUnit, Supplier<T> task) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待waitTime时间，获取成功后由WatchDog自动续期
            boolean isLocked = lock.tryLock(waitTime, timeUnit);
            if (isLocked) {
                // 执行任务，WatchDog会自动续期（默认每10秒续期一次，续期30秒）
                return task.get();
            }
            // 未获取到锁，返回null
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取分布式锁被中断", e);
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 尝试获取锁并执行无返回值任务（带等待时间 + 自动续期）
     * 使用 Redisson 的 WatchDog 机制自动续期
     * 
     * @param lockKey    锁的 key
     * @param waitTime   最大等待时间（获取锁的超时时间）
     * @param timeUnit   时间单位
     * @param task       需要执行的任务（无返回值）
     * @return 是否成功执行任务（true：获取锁成功并执行，false：未获取到锁）
     */
    public boolean tryExecuteWithLockAndWatchdog(String lockKey, long waitTime, TimeUnit timeUnit, Runnable task) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，等待waitTime时间，获取成功后由WatchDog自动续期
            boolean isLocked = lock.tryLock(waitTime, timeUnit);
            if (isLocked) {
                // 执行任务，WatchDog会自动续期
                task.run();
                return true;
            }
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取分布式锁被中断", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 手动获取锁（需手动调用 unlock 释放，谨慎使用）
     *
     * @param lockKey 锁的 key
     * @return 锁对象
     */
    public RLock getLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    /**
     * 手动释放锁（配合 getLock 使用）
     *
     * @param lock 锁对象
     */
    public void unlock(RLock lock) {
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}