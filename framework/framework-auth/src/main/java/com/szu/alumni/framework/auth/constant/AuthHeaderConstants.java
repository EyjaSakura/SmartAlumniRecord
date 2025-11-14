package com.szu.alumni.framework.auth.constant;

/**
 * 用户上下文相关请求头常量
 * 统一维护网关与后端服务之间传递的头信息，避免写死字符串导致维护困难
 *
 * 注意：所有常量仅允许读取，不允许修改
 * 
 * 作者：SmartAlumniRecord
 */
public final class AuthHeaderConstants {

    /**
     * 用户ID请求头Key
     */
    public static final String HEADER_USER_ID = "X-User-Id";

    /**
     * 用户名请求头Key
     */
    public static final String HEADER_USERNAME = "X-Username";

    /**
     * 仅在用户为学院管理员角色下使用
     * 管理学院id (0-全部 其它对应相应学院id)请求头Key
     */
    public static final String HEADER_COLLEGE_LEADER_ID = "X-College-Leader";


    /**
     * 私有构造函数，禁止外部实例化
     */
    private AuthHeaderConstants() {
        // 工具类无需实例化
    }
}

