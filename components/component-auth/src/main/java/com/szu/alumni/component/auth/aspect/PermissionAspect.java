package com.szu.alumni.component.auth.aspect;

import cn.hutool.core.util.ArrayUtil;
import com.szu.alumni.component.auth.annotation.RequirePermission;
import com.szu.alumni.component.auth.service.PermissionService;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 权限校验切面
 * 拦截带有 @RequirePermission 注解的方法，进行权限校验
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Aspect
@Component
@Order(100)  // 设置切面优先级，确保在用户上下文拦截器之后执行
@RequiredArgsConstructor
public class PermissionAspect {

    private final PermissionService permissionCacheService;

    /**
     * 环绕通知：拦截带有 @RequirePermission 注解的方法
     * 
     * @param joinPoint 切入点
     * @param requirePermission 权限注解
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, RequirePermission requirePermission) throws Throwable {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        // 未登录用户直接拒绝访问
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 获取需要的权限标识
        String[] permissionCodes = requirePermission.value();
        
        // 如果没有指定权限，直接放行
        if (ArrayUtil.isEmpty(permissionCodes)) {
            log.warn("权限注解未指定权限标识，直接放行：method={}", getMethodName(joinPoint));
            return joinPoint.proceed();
        }

        // 根据逻辑关系进行权限校验
        boolean hasPermission;
        if (requirePermission.logical() == RequirePermission.Logical.OR) {
            // OR逻辑：拥有任意一个权限即可
            hasPermission = permissionCacheService.hasAnyPermission(userId, permissionCodes);
            if (!hasPermission) {
                log.warn("权限不足（OR），用户ID：{}，需要权限之一：{}，方法：{}", 
                        userId, ArrayUtil.toString(permissionCodes), getMethodName(joinPoint));
            }
        } else {
            // AND逻辑：必须拥有所有权限
            hasPermission = permissionCacheService.hasAllPermissions(userId, permissionCodes);
            if (!hasPermission) {
                log.warn("权限不足（AND），用户ID：{}，需要全部权限：{}，方法：{}", 
                        userId, ArrayUtil.toString(permissionCodes), getMethodName(joinPoint));
            }
        }

        // 权限校验失败，抛出异常
        if (!hasPermission) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 权限校验通过，执行目标方法
        log.debug("权限校验通过，用户ID：{}，权限：{}，方法：{}", 
                userId, ArrayUtil.toString(permissionCodes), getMethodName(joinPoint));
        return joinPoint.proceed();
    }

    /**
     * 获取方法的完整名称
     * 
     * @param joinPoint 切入点
     * @return 方法名称
     */
    private String getMethodName(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return method.getDeclaringClass().getName() + "." + method.getName();
    }
}

