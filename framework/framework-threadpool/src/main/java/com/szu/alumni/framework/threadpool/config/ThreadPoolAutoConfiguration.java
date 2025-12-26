package com.szu.alumni.framework.threadpool.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池自动配置类
 * 启用异步支持和定时任务调度，并配置全局线程池
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
@EnableAsync  // 启用异步支持，使 @Async 注解生效
@EnableScheduling  // 启用定时任务调度，使 @Scheduled 注解生效
@ComponentScan(basePackages = "com.szu.alumni.framework.threadpool")
public class ThreadPoolAutoConfiguration {

    public ThreadPoolAutoConfiguration() {
        log.info("线程池模块自动配置已加载，异步支持和定时任务调度已启用");
    }


    /**
     * 配置缓存专用的异步任务执行器
     * 专门用于缓存双删等场景
     *
     * @return 缓存专用线程池执行器
     */
    @Bean(name = "cacheAsyncExecutor")
    public Executor cacheAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 获取CPU核心数
        int processors = Runtime.getRuntime().availableProcessors();
        
        // 核心线程数：较小的核心线程数（缓存操作通常是IO密集型）
        executor.setCorePoolSize(Math.max(2, processors / 2));
        
        // 最大线程数：CPU核心数
        executor.setMaxPoolSize(processors);
        
        // 队列容量：2000个任务（缓存操作较快，队列不需要太大）
        executor.setQueueCapacity(2000);
        
        // 线程空闲时间（秒）：30秒后回收空闲线程
        executor.setKeepAliveSeconds(30);
        
        // 线程名称前缀
        executor.setThreadNamePrefix("cache-async-");
        
        // 拒绝策略：由调用线程执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(30);
        
        // 初始化线程池
        executor.initialize();
        
        log.info("缓存异步线程池配置完成: corePoolSize={}, maxPoolSize={}, queueCapacity={}", 
                executor.getCorePoolSize(), executor.getMaxPoolSize(), executor.getQueueCapacity());
        
        return executor;
    }

    /**
     * 配置日志专用的异步任务执行器
     * 专门用于异步保存操作日志到数据库
     *
     * @return 日志专用线程池执行器
     */
    @Bean(name = "logExecutor")
    public Executor logExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数：日志写入通常不频繁，设置较小
        executor.setCorePoolSize(2);
        // 最大线程数：高峰期可能并发写入多条日志
        executor.setMaxPoolSize(10);
        // 队列容量：缓冲待执行的日志任务
        executor.setQueueCapacity(200);
        // 线程空闲时间（秒）：60秒后回收空闲线程
        executor.setKeepAliveSeconds(60);
        // 线程名称前缀：方便日志排查
        executor.setThreadNamePrefix("log-async-");
        // 拒绝策略：日志写入失败不应该影响主业务，使用CallerRunsPolicy（调用者线程执行）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(60);
        
        // 初始化线程池
        executor.initialize();
        
        log.info("日志异步线程池配置完成: corePoolSize=2, maxPoolSize=10, queueCapacity=200");
        
        return executor;
    }

    /**
     * 配置定时任务专用的异步任务执行器（@Async 专用）
     * 用于需要异步执行的任务
     *
     * @return 异步任务执行器
     */
    @Bean(name = "scheduledTaskExecutor")
    public Executor scheduledTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 获取CPU核心数
        int processors = Runtime.getRuntime().availableProcessors();
        // 核心线程数：较小的核心线程数（缓存操作通常是IO密集型）
        executor.setCorePoolSize(Math.max(2, processors / 2));
        // 最大线程数：CPU核心数
        executor.setMaxPoolSize(processors);
        // 队列容量：异步任务队列
        executor.setQueueCapacity(2000);
        // 线程空闲时间（秒）：60秒后回收空闲线程
        executor.setKeepAliveSeconds(60);
        // 线程名称前缀：方便日志排查
        executor.setThreadNamePrefix("async-task-");
        // 拒绝策略：使用CallerRunsPolicy（调用者线程执行）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(60);
        
        // 初始化线程池
        executor.initialize();
        
        log.info("异步任务线程池配置完成: corePoolSize=2, maxPoolSize=5, queueCapacity=100");
        
        return executor;
    }

    /**
     * 配置定时任务调度器（@Scheduled 专用）
     * Spring Boot 会自动使用这个 TaskScheduler 来执行所有的 @Scheduled 定时任务
     * 
     * 注意：Bean 名称必须是 "taskScheduler" 或使用 @Primary，Spring 才会自动使用它
     *
     * @return 定时任务调度器
     */
    @Bean(name = "taskScheduler")
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        
        // 线程池大小（定时任务通常不需要太多线程）
        scheduler.setPoolSize(5);
        
        // 线程名称前缀（方便在日志中识别定时任务线程）
        scheduler.setThreadNamePrefix("scheduled-");
        
        // 等待所有任务结束后再关闭线程池
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间（秒）
        scheduler.setAwaitTerminationSeconds(60);
        
        // 拒绝策略：定时任务使用CallerRunsPolicy
        scheduler.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 初始化调度器
        scheduler.initialize();
        
        log.info("定时任务调度器配置完成: poolSize=5, threadNamePrefix=scheduled-");
        
        return scheduler;
    }
}

