package com.szu.alumni.framework.retrofit.interceptor;


import com.github.lianjiatech.retrofit.spring.boot.interceptor.BasePathMatchInterceptor;
import okhttp3.MediaType;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;

/**
 * Content-Type 修复拦截器
 * 
 * <p>问题背景：
 * <ul>
 *   <li>某些第三方接口响应缺少 Content-Type 头</li>
 *   <li>导致 Retrofit 的 Jackson 转换器无法识别响应格式</li>
 *   <li>从而无法正确反序列化响应体</li>
 * </ul>
 * 
 * <p>解决方案：
 * <ul>
 *   <li>为所有缺少 Content-Type 的响应自动添加 application/json 类型</li>
 *   <li>保持原有响应体内容不变</li>
 *   <li>确保 Jackson 转换器能够正常工作</li>
 * </ul>
 * 
 * <p>使用方式：
 * <pre>
 * &#64;RetrofitClient(baseUrl = "${api.url}")
 * &#64;Intercept(handler = ContentTypeInterceptor.class)
 * public interface MyHttpClient {
 *     // ...
 * }
 * </pre>
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
public class ContentTypeInterceptor extends BasePathMatchInterceptor {

    private static final MediaType JSON_MEDIA_TYPE = 
            MediaType.parse("application/json; charset=utf-8");

    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Response originalResponse = chain.proceed(chain.request());
        
        // 如果响应已经有 Content-Type，直接返回
        if (originalResponse.body() != null && 
            originalResponse.body().contentType() != null) {
            return originalResponse;
        }
        
        // 如果响应体存在但缺少 Content-Type，添加 JSON 类型
        if (originalResponse.body() != null) {
            ResponseBody originalBody = originalResponse.body();
            byte[] bodyBytes = originalBody.bytes();
            ResponseBody newBody = ResponseBody.create(bodyBytes, JSON_MEDIA_TYPE);
            
            return originalResponse.newBuilder()
                    .body(newBody)
                    .header("Content-Type", "application/json; charset=utf-8")
                    .build();
        }
        
        return originalResponse;
    }
}

