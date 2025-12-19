package com.szu.alumni.component.retrofit.client.tencent;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.github.lianjiatech.retrofit.spring.boot.interceptor.Intercept;
import com.szu.alumni.component.common.dto.tencent.request.TextModerationRequest;
import com.szu.alumni.component.common.dto.tencent.response.TextModerationResponse;
import com.szu.alumni.component.common.dto.tencent.response.TencentCloudResponse;
import com.szu.alumni.framework.retrofit.interceptor.TencentCloudSignInterceptor;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;

import static com.szu.alumni.framework.retrofit.interceptor.TencentCloudSignInterceptor.*;

/**
 * 腾讯云 API HTTP 客户端
 * 
 * <p>提供腾讯云内容安全服务接口
 * 
 * <p>接口说明：
 * <ul>
 *   <li>文本内容安全检测：识别文本中的色情、违法等风险内容</li>
 *   <li>AI生成识别：判断文本是否为AI工具生成</li>
 * </ul>
 * 
 * <p>认证方式：TC3-HMAC-SHA256 签名
 * 
 * @author SZU Alumni Team
 */
@RetrofitClient(baseUrl = "${baseurl.tencent.cloud:https://tms.tencentcloudapi.com}")
@Intercept(handler = TencentCloudSignInterceptor.class)
public interface TencentCloudHttpClient {
    
    /**
     * 文本内容安全检测
     * 
     * <p>识别文本中是否存在色情、违法等风险，返回处置建议、风险标签及置信度
     * 
     * <p>文本长度限制：最长10,000个字符（以Unicode编码计量）
     * <p>请求频率：默认1000次/秒
     * 
     * @param secretId 腾讯云 SecretId
     * @param secretKey 腾讯云 SecretKey
     * @param service 服务名称（固定为：tms）
     * @param action 接口名称（固定为：TextModeration）
     * @param version 接口版本（固定为：2020-12-29）
     * @param region 地域参数（如：ap-guangzhou）
     * @param request 检测请求
     * @return 检测响应
     */
    @POST("/")
    @Headers("Content-Type: application/json; charset=utf-8")
    TencentCloudResponse<TextModerationResponse> textModeration(
            @Header(HEADER_SECRET_ID) String secretId,
            @Header(HEADER_SECRET_KEY) String secretKey,
            @Header(HEADER_SERVICE) String service,
            @Header("X-TC-Action") String action,
            @Header("X-TC-Version") String version,
            @Header("X-TC-Region") String region,
            @Body TextModerationRequest request
    );
}

