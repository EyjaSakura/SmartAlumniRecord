package com.szu.alumni.framework.kafka.core;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 批量消费队列管理器
 * 
 * <p>提供两种触发策略：</p>
 * <ul>
 *   <li>策略1：队列大小达到阈值时立即触发</li>
 *   <li>策略2：定时检查队列并触发消费</li>
 * </ul>
 * 
 * @param <T> 消息类型
 * @author SmartAlumniRecord
 */
@Slf4j
public class BatchConsumerQueueManager<T> {

    private final int queueCapacity;
    private final int batchSize;
    private final int scheduleInterval;
    private final String consumerName;

    /**
     * 内存队列
     */
    private LinkedBlockingQueue<T> queue;

    /**
     * 定时调度线程池
     */
    private ScheduledExecutorService scheduler;

    /**
     * 批量消费回调接口
     */
    @Setter
    private BatchConsumeCallback<T> callback;

    /**
     * 构造函数
     * 
     * @param queueCapacity 队列容量
     * @param batchSize 批量大小阈值
     * @param scheduleInterval 定时检查间隔（秒）
     * @param consumerName 消费者名称（用于日志标识）
     */
    public BatchConsumerQueueManager(int queueCapacity, int batchSize, int scheduleInterval, String consumerName) {
        this.queueCapacity = queueCapacity;
        this.batchSize = batchSize;
        this.scheduleInterval = scheduleInterval;
        this.consumerName = consumerName;
    }

    /**
     * 构造函数（无消费者名称）
     */
    public BatchConsumerQueueManager(int queueCapacity, int batchSize, int scheduleInterval) {
        this(queueCapacity, batchSize, scheduleInterval, "unknown");
    }

    /**
     * 初始化队列和调度器
     */
    public void init() {
        // 初始化队列
        queue = new LinkedBlockingQueue<>(queueCapacity);

        // 初始化定时器
        scheduler = new ScheduledThreadPoolExecutor(1, r -> {
            Thread thread = new Thread(r, "batch-consumer-scheduler-" + consumerName);
            thread.setDaemon(true);
            return thread;
        });

        // 启动定时任务 (策略2: 定时触发)
        scheduler.scheduleAtFixedRate(
                this::scheduledConsume,
                scheduleInterval,
                scheduleInterval,
                TimeUnit.SECONDS
        );

        log.info("[{}] 批量消费队列管理器初始化完成: capacity={}, batchSize={}, interval={}s",
                consumerName, queueCapacity, batchSize, scheduleInterval);
    }

    /**
     * 添加消息到队列
     *
     * @param message 消息
     * @return 是否添加成功
     */
    public boolean offer(T message) {
        boolean success = queue.offer(message);

        if (!success) {
            log.warn("[{}] 队列已满，消息添加失败，将触发立即消费", consumerName);
            return false;
        }

        // 策略1: 检查队列是否达到批量大小
        if (queue.size() >= batchSize) {
            log.info("[{}] 队列达到批量大小 {}, 触发批量消费", consumerName, batchSize);
            consumeImmediately();
        }

        return true;
    }

    /**
     * 批量添加消息
     */
    public boolean offerAll(List<T> messages) {
        for (T message : messages) {
            if (!offer(message)) {
                // 队列满了，触发立即消费
                consumeImmediately();
                // 重试添加
                if (!offer(message)) {
                    log.error("[{}] 消息添加失败，即使在消费后: {}", consumerName, message);
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 定时消费 (策略2)
     */
    private void scheduledConsume() {
        int size = queue.size();
        if (size == 0) {
            return;
        }

        log.info("[{}] 定时触发批量消费: 当前队列大小={}", consumerName, size);
        doConsume(Math.min(size, batchSize));
    }

    /**
     * 立即消费 (策略1: 队列满)
     */
    private void consumeImmediately() {
        int size = queue.size();
        if (size == 0) {
            return;
        }

        log.info("[{}] 队列满触发批量消费: 当前队列大小={}", consumerName, size);
        doConsume(Math.min(size, batchSize));
    }

    /**
     * 执行批量消费
     */
    private synchronized void doConsume(int count) {
        List<T> batch = new ArrayList<>(count);

        // 从队列中取出消息
        queue.drainTo(batch, count);

        if (batch.isEmpty()) {
            return;
        }

        try {
            // 调用回调函数批量处理
            if (callback != null) {
                callback.onBatchConsume(batch);
                log.info("[{}] 批量消费成功: 本批次处理 {} 条消息", consumerName, batch.size());
            } else {
                log.warn("[{}] 未设置批量消费回调，消息被丢弃", consumerName);
            }
        } catch (Exception e) {
            log.error("[{}] 批量消费失败: size={}", consumerName, batch.size(), e);
            // 消费失败，消息重新入队 (或者写入死信队列)
            queue.addAll(batch);
        }
    }

    /**
     * 获取队列当前大小
     */
    public int getQueueSize() {
        return queue.size();
    }

    /**
     * 强制刷新队列 (用于服务关闭时)
     */
    public void flush() {
        int size = queue.size();
        if (size > 0) {
            log.info("[{}] 服务关闭，强制刷新队列: size={}", consumerName, size);
            doConsume(size);
        }
    }

    @PreDestroy
    public void destroy() {
        log.info("[{}] 批量消费队列管理器关闭中...", consumerName);
        
        // 关闭定时器
        if (scheduler != null) {
            scheduler.shutdown();
            
            try {
                if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        // 刷新剩余消息
        flush();
        
        log.info("[{}] 批量消费队列管理器已关闭", consumerName);
    }

    /**
     * 批量消费回调接口
     */
    @FunctionalInterface
    public interface BatchConsumeCallback<T> {
        /**
         * 批量消费消息
         * 
         * @param messages 消息列表
         * @throws Exception 消费异常
         */
        void onBatchConsume(List<T> messages) throws Exception;
    }
}

