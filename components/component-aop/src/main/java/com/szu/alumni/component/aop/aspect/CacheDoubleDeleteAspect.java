package com.szu.alumni.component.aop.aspect;

import cn.hutool.core.util.StrUtil;
import com.szu.alumni.component.aop.annotation.CacheDoubleDelete;
import com.szu.alumni.component.aop.util.SpELExpressionParser;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.utils.RedisClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * 缓存双删切面
 * 实现缓存双删策略的AOP切面
 * <p>
 * 执行流程：
 * 1. 第一次删除缓存（同步）
 * 2. 执行目标方法（数据库更新）
 * 3. 延迟后再次删除缓存（异步）
 * <p>
 * 切面顺序设置为 LOWEST_PRECEDENCE - 1，确保在事务切面之后执行
 * 这样可以在事务提交后再执行异步删除，保证数据一致性
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
@Order(Ordered.LOWEST_PRECEDENCE - 1)
public class CacheDoubleDeleteAspect {

    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;
    private final SpELExpressionParser spELExpressionParser;

    {
        // 实例初始化块，用于验证Aspect是否被正确加载
        log.info("CacheDoubleDeleteAspect 实例已创建");
    }

    /**
     * 环绕通知：实现缓存双删逻辑
     *
     * @param joinPoint           切点
     * @param cacheDoubleDelete 缓存双删注解
     * @return 方法执行结果
     * @throws Throwable 方法执行异常
     */
    @Around("@annotation(cacheDoubleDelete)")
    public Object around(ProceedingJoinPoint joinPoint, CacheDoubleDelete cacheDoubleDelete) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        log.info("缓存双删切面被触发: method={}, annotation={}", methodName, cacheDoubleDelete);
        
        // 1. 判断是否启用
        if (!cacheDoubleDelete.enabled()) {
            log.debug("缓存双删已禁用，跳过处理: method={}", methodName);
            return joinPoint.proceed();
        }

        // 2. 解析缓存key或prefix
        List<String> cacheKeys = parseCacheKeys(joinPoint, cacheDoubleDelete);
        String cachePrefix = parseCachePrefix(joinPoint, cacheDoubleDelete);

        // 3. 第一次删除缓存（同步）
        deleteCache(cacheKeys, cachePrefix, "第一次删除");

        // 4. 执行目标方法
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            log.error("缓存双删-目标方法执行失败: method={}", joinPoint.getSignature().getName(), e);
            throw e;
        }

        // 5. 异步延迟删除缓存（第二次删除）
        long delayMillis = cacheDoubleDelete.delayMillis();
        cacheAsyncHelper.delayExecute(() -> {
            deleteCache(cacheKeys, cachePrefix, "第二次删除");
        }, delayMillis);

        log.debug("缓存双删执行完成: method={}, delayMillis={}ms", 
                joinPoint.getSignature().getName(), delayMillis);

        return result;
    }

    /**
     * 解析缓存keys（支持SpEL表达式）
     *
     * @param joinPoint           切点
     * @param cacheDoubleDelete 缓存双删注解
     * @return 解析后的缓存key列表
     */
    private List<String> parseCacheKeys(ProceedingJoinPoint joinPoint, CacheDoubleDelete cacheDoubleDelete) {
        List<String> cacheKeys = new ArrayList<>();

        // 优先使用keys数组
        String[] keys = cacheDoubleDelete.keys();
        if (keys != null && keys.length > 0) {
            for (String keyExpression : keys) {
                String parsedKey = spELExpressionParser.parseExpression(joinPoint, keyExpression);
                if (StrUtil.isNotBlank(parsedKey)) {
                    cacheKeys.add(parsedKey);
                }
            }
        } else {
            // 使用单个key
            String keyExpression = cacheDoubleDelete.key();
            if (StrUtil.isNotBlank(keyExpression)) {
                String parsedKey = spELExpressionParser.parseExpression(joinPoint, keyExpression);
                if (StrUtil.isNotBlank(parsedKey)) {
                    cacheKeys.add(parsedKey);
                }
            }
        }

        return cacheKeys;
    }

    /**
     * 解析缓存prefix（支持SpEL表达式）
     *
     * @param joinPoint           切点
     * @param cacheDoubleDelete 缓存双删注解
     * @return 解析后的缓存prefix
     */
    private String parseCachePrefix(ProceedingJoinPoint joinPoint, CacheDoubleDelete cacheDoubleDelete) {
        String prefixExpression = cacheDoubleDelete.prefix();
        if (StrUtil.isBlank(prefixExpression)) {
            return null;
        }
        // 使用SpEL解析表达式
        return spELExpressionParser.parseExpression(joinPoint, prefixExpression);
    }

    /**
     * 删除缓存
     *
     * @param cacheKeys  缓存key列表
     * @param cachePrefix 缓存前缀
     * @param step 删除步骤（用于日志）
     */
    private void deleteCache(List<String> cacheKeys, String cachePrefix, String step) {
        try {
            // 优先使用prefix删除（批量删除）
            if (StrUtil.isNotBlank(cachePrefix)) {
                Long deletedCount = redisClient.deleteByPrefix(cachePrefix);
                log.debug("缓存双删-{}: prefix={}, deletedCount={}", step, cachePrefix, deletedCount);
            } else if (!cacheKeys.isEmpty()) {
                // 删除指定的keys
                for (String cacheKey : cacheKeys) {
                    redisClient.delete(cacheKey);
                    log.debug("缓存双删-{}: key={}", step, cacheKey);
                }
            } else {
                log.warn("缓存双删-{}: 未指定缓存key或prefix，跳过删除", step);
            }
        } catch (Exception e) {
            // 缓存删除失败不应该影响主业务流程
            log.error("缓存双删-{}失败: keys={}, prefix={}", step, cacheKeys, cachePrefix, e);
        }
    }
}

