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
     * 配置默认的异步任务执行器
     * 为 @Async 注解提供线程池支持
     *
     * @return 线程池执行器
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 获取CPU核心数
        int processors = Runtime.getRuntime().availableProcessors();
        
        // 核心线程数：CPU核心数
        executor.setCorePoolSize(processors);
        
        // 最大线程数：CPU核心数 * 2
        executor.setMaxPoolSize(processors * 2);
        
        // 队列容量：200个任务
        executor.setQueueCapacity(200);
        
        // 线程空闲时间（秒）：60秒后回收空闲线程
        executor.setKeepAliveSeconds(60);
        
        // 线程名称前缀
        executor.setThreadNamePrefix("async-task-");
        
        // 拒绝策略：由调用线程执行（避免任务丢失）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间（秒）：最多等待60秒
        executor.setAwaitTerminationSeconds(60);
        
        // 初始化线程池
        executor.initialize();
        
        log.info("默认异步线程池配置完成: corePoolSize={}, maxPoolSize={}, queueCapacity={}", 
                executor.getCorePoolSize(), executor.getMaxPoolSize(), executor.getQueueCapacity());
        
        return executor;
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
        
        // 队列容量：100个任务（缓存操作较快，队列不需要太大）
        executor.setQueueCapacity(100);
        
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
}

