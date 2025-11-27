package com.szu.alumni.framework.feign.interceptor;

import com.szu.alumni.framework.auth.constant.AuthHeaderConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.List;

/**
 * Feign请求拦截器
 * 用于在Feign请求中传递请求头信息

 * 功能：
 * 1. 传递用户认证信息（Authorization、X-User-Id等）
 * 2. 传递链路追踪信息（Trace-Id等）
 * 3. 传递自定义请求头
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class FeignRequestInterceptor implements RequestInterceptor {

    /**
     * 需要传递的请求头列表
     * 这些请求头会从当前请求中提取，并传递给Feign请求
     */
    private static final List<String> HEADER_NAMES = List.of(
            "Authorization",        // Token认证
            AuthHeaderConstants.HEADER_USER_ID,           // 用户ID
            AuthHeaderConstants.HEADER_USERNAME,          // 用户名
            AuthHeaderConstants.HEADER_COLLEGE_LEADER_ID, // 学院负责人ID
            "X-Device-Id",         // 设备ID
            "X-Trace-Id",          // 链路追踪ID
            "X-Request-Id"         // 请求ID
    );

    @Override
    public void apply(RequestTemplate template) {
        // 获取当前请求的RequestAttributes
        ServletRequestAttributes attributes = 
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            log.debug("当前线程没有绑定请求上下文，跳过请求头传递");
            return;
        }

        HttpServletRequest request = attributes.getRequest();

        // 遍历需要传递的请求头
        for (String headerName : HEADER_NAMES) {
            String headerValue = request.getHeader(headerName);
            if (headerValue != null) {
                // 添加请求头到Feign请求
                template.header(headerName, headerValue);
                log.debug("传递请求头: {}={}", headerName, headerValue);
            }
        }

        // 可选：传递所有以"X-"开头的自定义请求头
        Enumeration<String> headerNames = request.getHeaderNames();
        if (headerNames != null) {
            while (headerNames.hasMoreElements()) {
                String name = headerNames.nextElement();
                // 传递所有X-开头的自定义请求头（但避免重复传递）
                if (name.startsWith("X-") && !HEADER_NAMES.contains(name)) {
                    String value = request.getHeader(name);
                    template.header(name, value);
                    log.debug("传递自定义请求头: {}={}", name, value);
                }
            }
        }
    }
}

