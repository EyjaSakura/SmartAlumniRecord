package com.szu.alumni.framework.retrofit.interceptor;

import com.github.lianjiatech.retrofit.spring.boot.interceptor.BasePathMatchInterceptor;
import okhttp3.*;

import java.io.IOException;

/**
 * 动态 BaseUrl 拦截器
 * 
 * <p>功能说明：
 * <ul>
 *   <li>根据请求头中的动态 BaseUrl 标记切换服务地址</li>
 *   <li>支持同一接口调用多个不同的服务地址</li>
 *   <li>自动移除自定义 Header，防止泄露</li>
 * </ul>
 * 
 * <p>使用场景：
 * <ul>
 *   <li>多租户场景：根据租户动态切换 API 地址</li>
 *   <li>多环境场景：开发/测试/生产环境动态切换</li>
 *   <li>灰度发布：部分流量切换到新版本服务</li>
 * </ul>
 * 
 * <p>使用方式：
 * <pre>
 * &#64;RetrofitClient(baseUrl = "${default.url}")
 * &#64;Intercept(handler = DynamicBaseUrlInterceptor.class)
 * public interface MyHttpClient {
 *     &#64;GET("/api/user")
 *     User getUser(&#64;Header("X-Dynamic-BaseUrl") String baseUrl);
 * }
 * </pre>
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
public class DynamicBaseUrlInterceptor extends BasePathMatchInterceptor {

    /**
     * 动态 BaseUrl 请求头名称
     */
    public static final String DYNAMIC_BASE_URL_HEADER = "X-Dynamic-BaseUrl";

    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        String baseUrl = originalRequest.header(DYNAMIC_BASE_URL_HEADER);

        // 如果请求头中包含动态 BaseUrl，则替换
        if (baseUrl != null && !baseUrl.isEmpty()) {
            HttpUrl newBase = HttpUrl.parse(baseUrl);
            if (newBase != null) {
                // 构建新的 URL
                HttpUrl newUrl = newBase.newBuilder()
                        .addEncodedPathSegments(originalRequest.url().encodedPath().substring(1))
                        .encodedQuery(originalRequest.url().encodedQuery())
                        .build();

                // 构建新的请求
                Request newRequest = originalRequest.newBuilder()
                        .url(newUrl)
                        .removeHeader(DYNAMIC_BASE_URL_HEADER)  // 移除自定义 Header，防止泄露
                        .build();

                return chain.proceed(newRequest);
            }
        }

        return chain.proceed(originalRequest);
    }
}

