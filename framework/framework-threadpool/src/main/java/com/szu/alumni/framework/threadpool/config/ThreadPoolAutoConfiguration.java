package com.szu.alumni.framework.threadpool.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池自动配置类
 * 启用异步支持并配置全局线程池
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
@EnableAsync  // 启用异步支持，使 @Async 注解生效
@ComponentScan(basePackages = "com.szu.alumni.framework.threadpool")
public class ThreadPoolAutoConfiguration {

    public ThreadPoolAutoConfiguration() {
        log.info("线程池模块自动配置已加载，异步支持已启用");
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
     * 配置定时任务专用的异步任务执行器
     * 专门用于执行定时任务（如冷帖升级热帖）
     *
     * @return 定时任务专用线程池执行器
     */
    @Bean(name = "scheduledTaskExecutor")
    public Executor scheduledTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数：定时任务通常固定数量
        executor.setCorePoolSize(2);
        // 最大线程数：允许适当扩展
        executor.setMaxPoolSize(5);
        // 队列容量：定时任务队列
        executor.setQueueCapacity(100);
        // 线程空闲时间（秒）：60秒后回收空闲线程
        executor.setKeepAliveSeconds(60);
        // 线程名称前缀：方便日志排查
        executor.setThreadNamePrefix("scheduled-task-");
        // 拒绝策略：定时任务使用CallerRunsPolicy（调用者线程执行）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 等待所有任务结束后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(60);
        
        // 初始化线程池
        executor.initialize();
        
        log.info("定时任务线程池配置完成: corePoolSize=2, maxPoolSize=5, queueCapacity=100");
        
        return executor;
    }
}

