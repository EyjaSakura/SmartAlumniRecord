package com.szu.alumni.component.retrofit.constants;

/**
 * Retrofit 常量定义
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
public interface RetrofitConstants {

    /**
     * 动态 BaseUrl 请求头名称
     */
    String DYNAMIC_BASE_URL_HEADER = "X-Dynamic-BaseUrl";

    /**
     * 默认超时时间（毫秒）
     */
    long DEFAULT_TIMEOUT_MS = 60000L;

    /**
     * 默认连接超时时间（毫秒）
     */
    long DEFAULT_CONNECT_TIMEOUT_MS = 10000L;

    /**
     * 默认读取超时时间（毫秒）
     */
    long DEFAULT_READ_TIMEOUT_MS = 60000L;

    /**
     * 默认写入超时时间（毫秒）
     */
    long DEFAULT_WRITE_TIMEOUT_MS = 60000L;
}

