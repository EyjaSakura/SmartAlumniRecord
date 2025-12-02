package com.szu.alumni.component.aop.aspect;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.aop.service.AsyncLogService;
import com.szu.alumni.component.aop.util.SpELExpressionParser;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import com.szu.alumni.component.common.enums.OperationStatusEnum;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.auth.util.DeviceInfo;
import com.szu.alumni.framework.auth.util.DeviceUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 * 拦截带有@Log注解的方法，记录操作日志
 * <p>
 * 执行流程：
 * 1. 记录方法开始时间
 * 2. 执行目标方法
 * 3. 计算耗时
 * 4. 收集操作信息（用户、IP、设备、参数、结果等）
 * 5. 异步保存日志到数据库
 * <p>
 * 注意：日志记录失败不应该影响主业务流程
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final AsyncLogService asyncLogService;
    private final SpELExpressionParser spELExpressionParser;
    private final ObjectMapper objectMapper;

    /**
     * 环绕通知：记录操作日志
     *
     * @param joinPoint 切点
     * @param logAnnotation 日志注解
     * @return 方法执行结果
     * @throws Throwable 方法执行异常
     */
    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint, Log logAnnotation) throws Throwable {
        // 记录方法开始时间，用于计算耗时
        long startTime = System.currentTimeMillis();

        // 执行目标方法
        Object result = null;
        Throwable exception = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            exception = e;
            throw e;
        } finally {
            // 无论成功还是失败，都要记录日志
            try {
                // 计算耗时（毫秒）
                long costTime = System.currentTimeMillis() - startTime;
                // 构建操作日志实体
                OperationLogEntity operationLog = buildOperationLog(joinPoint, logAnnotation, result, exception, costTime);
                // 异步保存日志（不阻塞主业务流程）
                asyncLogService.saveLog(operationLog);
            } catch (Exception e) {
                // 日志记录失败不应该影响主业务流程，只记录错误日志
                log.error("操作日志记录失败: method={}", joinPoint.getSignature().getName(), e);
            }
        }
    }

    /**
     * 构建操作日志实体
     *
     * @param joinPoint 切点
     * @param logAnnotation 日志注解
     * @param result    方法执行结果
     * @param exception 异常信息（如果有）
     * @param costTime  耗时（毫秒）
     * @return 操作日志实体
     */
    private OperationLogEntity buildOperationLog(ProceedingJoinPoint joinPoint, Log logAnnotation, 
                                                  Object result, Throwable exception, long costTime) {
        OperationLogEntity.OperationLogEntityBuilder builder = OperationLogEntity.builder();

        // 1. 基本信息：模块、操作类型、描述
        builder.module(logAnnotation.module())
                .action(logAnnotation.action())
                .description(parseDescription(joinPoint, logAnnotation));

        // 2. 操作人信息：从UserContextHolder获取当前登录用户
        Long operatorId = UserContextHolder.getUserId();
        String operatorName = UserContextHolder.getUsername();
        builder.operatorId(operatorId != null ? operatorId : 0L)
                .operatorName(operatorName != null ? operatorName : "系统");

        // 3. 请求信息：从HttpServletRequest获取
        HttpServletRequest request = getHttpServletRequest();
        if (request != null) {
            builder.requestUrl(request.getRequestURI())
                    .requestMethod(request.getMethod());
        }

        // 4. 设备信息：使用DeviceUtil获取
        try {
            DeviceInfo deviceInfo = DeviceUtil.getDeviceInfo();
            if (deviceInfo != null) {
                builder.operatorIp(deviceInfo.getIp())
                        .userAgent(DeviceUtil.getUserAgent(request))
                        .deviceType(deviceInfo.getDeviceType())
                        .deviceName(deviceInfo.getDeviceName());
            }
        } catch (Exception e) {
            log.warn("获取设备信息失败", e);
        }

        // 5. 请求参数：根据注解配置决定是否记录
        if (logAnnotation.saveParams()) {
            builder.requestParams(parseRequestParams(joinPoint));
        }

        // 6. 响应结果：根据注解配置决定是否记录
        if (logAnnotation.saveResult() && result != null) {
            builder.responseResult(parseResponseResult(result));
        }

        // 7. 操作状态和错误信息
        if (exception != null) {
            // 失败
            builder.status(OperationStatusEnum.FAILURE)
                    .errorMsg(getExceptionMessage(exception));
        } else {
            // 成功
            builder.status(OperationStatusEnum.FAILURE);
        }

        // 8. 耗时
        builder.costTime(costTime);

        return builder.build();
    }

    /**
     * 解析操作描述（支持SpEL表达式）
     *
     * @param joinPoint 切点
     * @param logAnnotation 日志注解
     * @return 解析后的描述
     */
    private String parseDescription(ProceedingJoinPoint joinPoint, Log logAnnotation) {
        String description = logAnnotation.description();
        // 如果描述为空，自动生成：模块 + 操作类型
        if (StrUtil.isBlank(description)) {
            return logAnnotation.module() + "-" + logAnnotation.action();
        }
        // 如果包含SpEL表达式，进行解析
        if (description.contains("#{")) {
            return spELExpressionParser.parseExpression(joinPoint, description);
        }
        return description;
    }

    /**
     * 解析请求参数（JSON格式）
     * 注意：敏感信息需要脱敏处理
     *
     * @param joinPoint 切点
     * @return JSON字符串
     */
    private String parseRequestParams(ProceedingJoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            if (args == null || args.length == 0) {
                return null;
            }

            // 构建参数Map，key为参数名，value为参数值
            Map<String, Object> paramsMap = new HashMap<>();
            String[] parameterNames = getParameterNames(joinPoint);
            
            for (int i = 0; i < args.length; i++) {
                String paramName = (i < parameterNames.length) ? parameterNames[i] : "arg" + i;
                Object paramValue = args[i];
                
                // 敏感字段脱敏处理
                if (isSensitiveField(paramName)) {
                    paramsMap.put(paramName, "***");
                } else {
                    paramsMap.put(paramName, paramValue);
                }
            }

            // 转换为JSON字符串
            return objectMapper.writeValueAsString(paramsMap);
        } catch (JsonProcessingException e) {
            log.warn("请求参数序列化失败", e);
            return "参数序列化失败";
        }
    }

    /**
     * 解析响应结果（JSON格式）
     *
     * @param result 方法返回值
     * @return JSON字符串
     */
    private String parseResponseResult(Object result) {
        try {
            // 如果返回值是简单类型，直接转字符串
            if (result instanceof String || result instanceof Number || result instanceof Boolean) {
                return String.valueOf(result);
            }
            // 复杂对象转为JSON
            return objectMapper.writeValueAsString(result);
        } catch (JsonProcessingException e) {
            log.warn("响应结果序列化失败", e);
            return "结果序列化失败";
        }
    }

    /**
     * 获取方法参数名数组
     *
     * @param joinPoint 切点
     * @return 参数名数组
     */
    private String[] getParameterNames(ProceedingJoinPoint joinPoint) {
        try {
            org.aspectj.lang.reflect.MethodSignature signature = 
                    (org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature();
            return signature.getParameterNames();
        } catch (Exception e) {
            log.warn("获取方法参数名失败", e);
            return new String[0];
        }
    }

    /**
     * 判断是否为敏感字段（需要脱敏）
     *
     * @param fieldName 字段名
     * @return 是否为敏感字段
     */
    private boolean isSensitiveField(String fieldName) {
        if (StrUtil.isBlank(fieldName)) {
            return false;
        }
        String lowerFieldName = fieldName.toLowerCase();
        // 常见的敏感字段关键词
        return lowerFieldName.contains("password") 
                || lowerFieldName.contains("pwd")
                || lowerFieldName.contains("token")
                || lowerFieldName.contains("secret")
                || lowerFieldName.contains("key");
    }

    /**
     * 获取异常信息
     *
     * @param exception 异常对象
     * @return 异常信息字符串
     */
    private String getExceptionMessage(Throwable exception) {
        if (exception == null) {
            return null;
        }
        String message = exception.getMessage();
        if (StrUtil.isBlank(message)) {
            message = exception.getClass().getName();
        }
        // 限制错误信息长度，避免过长
        return message.length() > 500 ? message.substring(0, 500) + "..." : message;
    }

    /**
     * 获取HttpServletRequest对象
     *
     * @return HttpServletRequest
     */
    private HttpServletRequest getHttpServletRequest() {
        try {
            ServletRequestAttributes attributes = 
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }
}

