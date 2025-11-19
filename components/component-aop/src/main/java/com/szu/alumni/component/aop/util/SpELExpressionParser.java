package com.szu.alumni.component.aop.util;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * SpEL表达式解析器
 * 用于解析注解中的SpEL表达式，支持方法参数、返回值等
 * <p>
 * 使用SimpleEvaluationContext确保安全性，只允许访问方法参数
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class SpELExpressionParser {

    /**
     * SpEL表达式解析器
     */
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * 表达式缓存，提升性能
     */
    private final ConcurrentHashMap<String, Expression> expressionCache = new ConcurrentHashMap<>();

    /**
     * 解析SpEL表达式
     * 支持方法参数访问，如：#{#userId}、#{#request.id}等
     *
     * @param joinPoint  切点
     * @param expression SpEL表达式，如："user:#{#userId}" 或 "alumni:user:permission:"
     * @return 解析后的字符串
     */
    public String parseExpression(ProceedingJoinPoint joinPoint, String expression) {
        // 如果表达式为空，直接返回
        if (StrUtil.isBlank(expression)) {
            return expression;
        }

        // 如果不包含SpEL表达式占位符，直接返回
        if (!expression.contains("#{")) {
            return expression;
        }

        try {
            // 创建安全的SpEL上下文（只允许访问方法参数，不允许访问系统属性）
            EvaluationContext context = createEvaluationContext(joinPoint);
            if (context == null) {
                log.warn("SpEL上下文创建失败，返回原表达式: expression={}", expression);
                return expression;
            }

            // 提取SpEL表达式部分（#{...}）
            // 支持格式：prefix#{#param}suffix 或 #{#param}
            StringBuilder result = new StringBuilder();
            int startIndex = 0;
            int placeholderStart;

            while ((placeholderStart = expression.indexOf("#{", startIndex)) != -1) {
                // 添加占位符前的普通文本
                result.append(expression, startIndex, placeholderStart);

                // 找到占位符结束位置
                int placeholderEnd = expression.indexOf("}", placeholderStart);
                if (placeholderEnd == -1) {
                    // 如果没有找到结束符，将剩余部分作为普通文本
                    result.append(expression.substring(placeholderStart));
                    break;
                }

                // 提取SpEL表达式内容（去掉#{和}）
                String spelExpression = expression.substring(placeholderStart + 2, placeholderEnd);

                // 从缓存获取或解析表达式
                Expression exp = expressionCache.computeIfAbsent(spelExpression,
                        key -> parser.parseExpression(key != null ? key : ""));

                // 执行表达式并获取结果
                Object value = exp.getValue(context);
                if (value != null) {
                    result.append(value);
                }

                // 继续查找下一个占位符
                startIndex = placeholderEnd + 1;
            }

            // 添加剩余部分
            if (startIndex < expression.length()) {
                result.append(expression.substring(startIndex));
            }

            return result.toString();
        } catch (Exception e) {
            log.error("SpEL表达式解析失败: expression={}, error={}", expression, e.getMessage(), e);
            // 解析失败时返回原表达式，避免影响业务逻辑
            return expression;
        }
    }

    /**
     * 创建SpEL评估上下文
     * 使用SimpleEvaluationContext确保安全性，只允许访问方法参数
     *
     * @param joinPoint 切点
     * @return 评估上下文
     */
    private EvaluationContext createEvaluationContext(ProceedingJoinPoint joinPoint) {
        // 创建简单的评估上下文（只读，更安全）
        SimpleEvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();

        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        // 将方法参数放入上下文，支持通过参数名访问
        if (parameterNames != null && args != null) {
            for (int i = 0; i < parameterNames.length && i < args.length; i++) {
                // 支持 #paramName 和 #p0, #p1 等格式
                String paramName = parameterNames[i];
                if (paramName != null) {
                    context.setVariable(paramName, args[i]);
                }
                context.setVariable("p" + i, args[i]);
            }
        }

        return context;
    }

    /**
     * 清除表达式缓存
     * 用于测试或动态更新场景
     */
    public void clearCache() {
        expressionCache.clear();
        log.debug("SpEL表达式缓存已清除");
    }
}

