package com.szu.alumni.framework.auth.context;

/**
 * 用户上下文持有者
 * 使用ThreadLocal存储当前线程的用户上下文信息
 * 
 * @author SmartAlumniRecord
 */
public class UserContextHolder {

    /**
     * 使用ThreadLocal存储用户上下文
     */
    private static final ThreadLocal<UserContext> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 设置用户上下文
     *
     * @param userContext 用户上下文
     */
    public static void setContext(UserContext userContext) {
        CONTEXT_HOLDER.set(userContext);
    }

    /**
     * 获取用户上下文
     *
     * @return 用户上下文
     */
    public static UserContext getContext() {
        return CONTEXT_HOLDER.get();
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {
        UserContext context = getContext();
        return context != null ? context.getUserId() : null;
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名
     */
    public static String getUsername() {
        UserContext context = getContext();
        return context != null ? context.getUsername() : null;
    }

    /**
     * 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
     */
    public static Long getCollegeLeaderId() {
        UserContext context = getContext();
        return context != null ? context.getCollegeLeaderId() : null;
    }

    /**
     * 清除用户上下文
     */
    public static void clear() {
        CONTEXT_HOLDER.remove();
    }
}

