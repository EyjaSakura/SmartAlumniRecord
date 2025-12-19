package com.szu.alumni.framework.retrofit.interceptor;

import com.github.lianjiatech.retrofit.spring.boot.interceptor.BasePathMatchInterceptor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okio.Buffer;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * 腾讯云 API 签名拦截器
 * 
 * <p>功能说明：
 * <ul>
 *   <li>实现腾讯云 API TC3-HMAC-SHA256 签名算法</li>
 *   <li>自动为请求添加必要的认证头部</li>
 *   <li>支持 POST JSON 请求格式</li>
 * </ul>
 * 
 * <p>签名算法：TC3-HMAC-SHA256
 * 
 * <p>使用方式：
 * <pre>
 * &#64;RetrofitClient(baseUrl = "https://tms.tencentcloudapi.com")
 * &#64;Intercept(handler = TencentCloudSignInterceptor.class)
 * public interface TencentCloudHttpClient { }
 * </pre>
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
@Slf4j
public class TencentCloudSignInterceptor extends BasePathMatchInterceptor {

    /**
     * SecretId 请求头名称
     */
    public static final String HEADER_SECRET_ID = "X-TC-SecretId";
    
    /**
     * SecretKey 请求头名称（用于传递密钥，不会真正发送到服务端）
     */
    public static final String HEADER_SECRET_KEY = "X-TC-SecretKey";
    
    /**
     * Service 请求头名称（如：tms）
     */
    public static final String HEADER_SERVICE = "X-TC-Service";
    
    private static final String ALGORITHM = "TC3-HMAC-SHA256";
    private static final String CONTENT_TYPE = "application/json; charset=utf-8";

    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        // 从请求头获取认证信息
        String secretId = originalRequest.header(HEADER_SECRET_ID);
        String secretKey = originalRequest.header(HEADER_SECRET_KEY);
        String service = originalRequest.header(HEADER_SERVICE);
        String action = originalRequest.header("X-TC-Action");
        String version = originalRequest.header("X-TC-Version");
        String region = originalRequest.header("X-TC-Region");
        
        if (secretId == null || secretKey == null || service == null) {
            log.warn("缺少必要的认证信息，跳过签名");
            return chain.proceed(originalRequest);
        }
        
        try {
            // 生成时间戳
            long timestamp = System.currentTimeMillis() / 1000;
            String timestampStr = String.valueOf(timestamp);
            
            // 获取日期（UTC+0）
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            String date = sdf.format(new Date(timestamp * 1000));
            
            // 获取请求体
            String payload = "";
            if (originalRequest.body() != null) {
                Buffer buffer = new Buffer();
                originalRequest.body().writeTo(buffer);
                payload = buffer.readString(StandardCharsets.UTF_8);
            }
            
            // 获取主机名
            String host = originalRequest.url().host();
            
            // 步骤1：拼接规范请求串
            String canonicalRequest = buildCanonicalRequest(
                    originalRequest.method(),
                    payload,
                    host,
                    action != null ? action.toLowerCase() : ""
            );
            
            // 步骤2：拼接待签名字符串
            String credentialScope = date + "/" + service + "/tc3_request";
            String hashedCanonicalRequest = sha256Hex(canonicalRequest);
            String stringToSign = ALGORITHM + "\n" + timestampStr + "\n" 
                    + credentialScope + "\n" + hashedCanonicalRequest;
            
            // 步骤3：计算签名
            byte[] secretDate = hmac256(("TC3" + secretKey).getBytes(StandardCharsets.UTF_8), date);
            byte[] secretService = hmac256(secretDate, service);
            byte[] secretSigning = hmac256(secretService, "tc3_request");
            String signature = bytesToHex(hmac256(secretSigning, stringToSign));
            
            // 步骤4：拼接 Authorization
            String authorization = ALGORITHM + " " 
                    + "Credential=" + secretId + "/" + credentialScope + ", "
                    + "SignedHeaders=content-type;host;x-tc-action, "
                    + "Signature=" + signature;
            
            // 构建新的请求
            Request newRequest = originalRequest.newBuilder()
                    .removeHeader(HEADER_SECRET_ID)
                    .removeHeader(HEADER_SECRET_KEY)
                    .removeHeader(HEADER_SERVICE)
                    .addHeader("Authorization", authorization)
                    .addHeader("Content-Type", CONTENT_TYPE)
                    .addHeader("X-TC-Timestamp", timestampStr)
                    .build();
            
            log.debug("腾讯云API签名完成：service={}, action={}", service, action);
            
            return chain.proceed(newRequest);
            
        } catch (Exception e) {
            log.error("腾讯云API签名失败：{}", e.getMessage(), e);
            throw new IOException("腾讯云API签名失败", e);
        }
    }
    
    /**
     * 构建规范请求串
     */
    private String buildCanonicalRequest(String method, String payload, String host, String action) 
            throws Exception {
        String hashedRequestPayload = sha256Hex(payload);
        String canonicalHeaders = "content-type:" + CONTENT_TYPE + "\n"
                + "host:" + host + "\n"
                + "x-tc-action:" + action + "\n";
        String signedHeaders = "content-type;host;x-tc-action";
        
        return method + "\n"
                + "/\n"
                + "\n"
                + canonicalHeaders + "\n"
                + signedHeaders + "\n"
                + hashedRequestPayload;
    }
    
    /**
     * SHA256 哈希并转十六进制小写
     */
    private String sha256Hex(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(d);
    }
    
    /**
     * HMAC-SHA256
     */
    private byte[] hmac256(byte[] key, String msg) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, mac.getAlgorithm());
        mac.init(secretKeySpec);
        return mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * 字节数组转十六进制小写字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

