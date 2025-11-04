package com.szu.alumni.framework.auth.interceptor;

import cn.hutool.core.util.StrUtil;
import com.szu.alumni.framework.auth.context.UserContext;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * 用户上下文拦截器
 * 功能：从网关传递的请求头中提取用户信息，并存储到ThreadLocal中
 * 在请求结束后清除ThreadLocal，防止内存泄漏
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
public class UserContextInterceptor implements HandlerInterceptor {

    /**
     * 用户ID请求头key
     */
    private static final String HEADER_USER_ID = "X-User-Id";

    /**
     * 用户名请求头key
     */
    private static final String HEADER_USERNAME = "X-Username";

    /**
     * 昵称请求头key
     */
    private static final String HEADER_NICKNAME = "X-Nickname";

    /**
     * 角色请求头key
     */
    private static final String HEADER_ROLES = "X-Roles";

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) throws Exception {
        // 从请求头中获取用户信息
        String userIdStr = request.getHeader(HEADER_USER_ID);
        String username = request.getHeader(HEADER_USERNAME);
        String nickname = request.getHeader(HEADER_NICKNAME);
        String roles = request.getHeader(HEADER_ROLES);

        // 如果请求头中包含用户ID，则构建用户上下文并存储
        if (StrUtil.isNotBlank(userIdStr)) {
            try {
                Long userId = Long.parseLong(userIdStr);
                // 构建用户上下文
                UserContext userContext = UserContext.builder()
                        .userId(userId)
                        .username(username)
                        .nickname(nickname)
                        .roles(roles)
                        .build();
                
                // 存储到ThreadLocal
                UserContextHolder.setContext(userContext);
                log.debug("用户上下文已设置：userId={}, username={}", userId, username);
            } catch (NumberFormatException e) {
                log.error("用户ID格式错误：{}", userIdStr, e);
            }
        }

        return true;
    }

    @Override
    public void postHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable ModelAndView modelAndView) throws Exception {
        // 请求处理完成后，可以在这里做一些后置处理
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable Exception ex) throws Exception {
        // 请求完全结束后，清除ThreadLocal，防止内存泄漏
        UserContextHolder.clear();
        log.debug("用户上下文已清除");
    }
}

