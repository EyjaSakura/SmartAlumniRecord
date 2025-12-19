package com.szu.alumni.component.retrofit.client.tencent;

import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.tms.v20200713.TmsClient;
import com.tencentcloudapi.tms.v20200713.models.TextModerationRequest;
import com.tencentcloudapi.tms.v20200713.models.TextModerationResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 腾讯云业务客户端
 * 
 * <p>功能说明：
 * <ul>
 *   <li>封装腾讯云API，提供统一的业务接口</li>
 *   <li>自动处理签名认证</li>
 *   <li>统一异常处理和响应校验</li>
 *   <li>提供简化版方法，方便快速调用</li>
 *   <li>支持配置热更新（@RefreshScope）</li>
 * </ul>
 * 
 * @author SZU Alumni Team
 */
@Slf4j
@Component
@RefreshScope
public class TencentCloudClient {
    
    @Resource
    private TencentCloudHttpClient tencentCloudHttpClient;
    
    /**
     * 腾讯云 SecretId
     */
    @Value("${tencent.cloud.secret-id}")
    private String secretId;
    
    /**
     * 腾讯云 SecretKey
     */
    @Value("${tencent.cloud.secret-key}")
    private String secretKey;
    
    /**
     * 腾讯云地域
     */
    @Value("${tencent.cloud.region:ap-guangzhou}")
    private String region;
    
    /**
     * 业务类型
     */
    @Value("${tencent.cloud.tms.biz-type:TencentCloudDefault}")
    private String bizType;
    
//    /**
//     * 文本内容安全检测（完整版）
//     *
//     * @param request 检测请求
//     * @return 检测响应
//     */
//    public TextModerationResponse textModeration(TextModerationRequest request) {
//        try {
//            log.info("调用腾讯云API-文本内容安全检测：dataId={}, type={}",
//                    request.getDataId(), request.getType());
//
//            // 校验密钥配置
//            validateCredentials();
//
//            // 调用腾讯云API
//            TencentCloudResponse<TextModerationResponse> response = tencentCloudHttpClient.textModeration(
//                    secretId,
//                    secretKey,
//                    "tms",                  // 服务名称
//                    "TextModeration",       // 接口名称
//                    "2020-12-29",          // 接口版本
//                    region,
//                    request
//            );
//
//            // 校验响应
//            validateResponse(response);
//
//            // 转换为业务对象
//            TextModerationResponse result = response.getData(TextModerationResponse.class);
//            log.info("文本内容安全检测完成：suggestion={}, label={}, score={}",
//                    result.getSuggestion(), result.getLabel(), result.getScore());
//
//            return result;
//
//        } catch (BusinessException e) {
//            throw e;
//        } catch (Exception e) {
//            log.error("调用腾讯云API失败：{}", e.getMessage(), e);
//            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR.getCode(),
//                    "文本内容安全检测失败：" + e.getMessage());
//        }
//    }
//
//    /**
//     * 文本内容安全检测（简化版）
//     *
//     * @param content 待检测文本内容（明文，会自动转为Base64）
//     * @return 检测响应
//     */
//    public TextModerationResponse textModeration(String content) {
//        return textModeration(content, null);
//    }
//
//    /**
//     * 文本内容安全检测（简化版，带数据ID）
//     *
//     * @param content 待检测文本内容（明文，会自动转为Base64）
//     * @param dataId 数据ID
//     * @return 检测响应
//     */
//    public TextModerationResponse textModeration(String content, String dataId) {
//        // 将文本转为Base64
//        String base64Content = Base64.getEncoder()
//                .encodeToString(content.getBytes(StandardCharsets.UTF_8));
//
//        // 构建请求
//        TextModerationRequest request = TextModerationRequest.builder()
//                .content(base64Content)
//                .bizType(bizType)
//                .dataId(dataId)
//                .sourceLanguage("zh")
//                .type("TEXT")
//                .build();
//
//        return textModeration(request);
//    }
//
//    /**
//     * 检测文本是否安全（快速判断）
//     *
//     * @param content 待检测文本内容
//     * @return true-安全（Pass），false-不安全（Block/Review）
//     */
//    public boolean isTextSafe(String content) {
//        try {
//            TextModerationResponse response = textModeration(content);
//            return response.isPass();
//        } catch (Exception e) {
//            log.error("文本安全检测失败：{}", e.getMessage(), e);
//            // 检测失败时，为安全起见，返回 false
//            return false;
//        }
//    }
//
//    /**
//     * 检测文本并获取风险标签
//     *
//     * @param content 待检测文本内容
//     * @return 风险标签（Normal/Porn/Abuse/Ad等），检测失败返回null
//     */
//    public String getTextRiskLabel(String content) {
//        try {
//            TextModerationResponse response = textModeration(content);
//            return response.getLabel();
//        } catch (Exception e) {
//            log.error("获取文本风险标签失败：{}", e.getMessage(), e);
//            return null;
//        }
//    }
//
//    /**
//     * AI生成识别
//     *
//     * @param content 待检测文本内容（明文，会自动转为Base64）
//     * @return 检测响应
//     */
//    public TextModerationResponse detectAIGenerated(String content) {
//        // 将文本转为Base64
//        String base64Content = Base64.getEncoder()
//                .encodeToString(content.getBytes(StandardCharsets.UTF_8));
//
//        // 构建请求
//        TextModerationRequest request = TextModerationRequest.builder()
//                .content(base64Content)
//                .bizType(bizType)
//                .sourceLanguage("zh")
//                .type("TEXT_AIGC")  // AI生成识别
//                .build();
//
//        return textModeration(request);
//    }
//
//    /**
//     * 校验密钥配置
//     */
//    private void validateCredentials() {
//        if (secretId == null || secretId.isEmpty()) {
//            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "腾讯云 SecretId 未配置");
//        }
//        if (secretKey == null || secretKey.isEmpty()) {
//            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "腾讯云 SecretKey 未配置");
//        }
//    }
//
//    /**
//     * 校验响应
//     */
//    private void validateResponse(TencentCloudResponse<?> response) {
//        if (response == null) {
//            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR.getCode(), "腾讯云API响应为空");
//        }
//
//        if (!response.isSuccess()) {
//            String errorMsg = String.format("腾讯云API调用失败：code=%s, message=%s",
//                    response.getErrorCode(), response.getErrorMessage());
//            log.error(errorMsg);
//            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR.getCode(), errorMsg);
//        }
//    }
//
//    /**
//     * SHA256 哈希并转十六进制小写
//     */
//    private String sha256Hex(String s) throws Exception {
//        MessageDigest md = MessageDigest.getInstance("SHA-256");
//        byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
//        return bytesToHex(d);
//    }
//
//    /**
//     * HMAC-SHA256
//     */
//    private byte[] hmac256(byte[] key, String msg) throws Exception {
//        Mac mac = Mac.getInstance("HmacSHA256");
//        SecretKeySpec secretKeySpec = new SecretKeySpec(key, mac.getAlgorithm());
//        mac.init(secretKeySpec);
//        return mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));
//    }
//
//    /**
//     * 字节数组转十六进制小写字符串
//     */
//    private String bytesToHex(byte[] bytes) {
//        StringBuilder sb = new StringBuilder();
//        for (byte b : bytes) {
//            sb.append(String.format("%02x", b));
//        }
//        return sb.toString();
//    }

    public TextModerationResponse test(String text){
        // 构建令牌
        Credential credential = new Credential(secretId, secretKey);
        // 创建客户端
        TmsClient client = new TmsClient(credential, region);
        
        // 将文本内容转为 Base64 编码
        String base64Content = Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
        
        // 创建请求
        TextModerationRequest request = new TextModerationRequest();
        request.setContent(base64Content);  // 使用 Base64 编码后的内容
        request.setBizType(bizType);
        request.setDataId("test");
        
        try {
            log.debug("文本内容安全检测：原文长度={}, Base64长度={}", text.length(), base64Content.length());
            TextModerationResponse textModerationResponse = client.TextModeration(request);
            return textModerationResponse;
        } catch (TencentCloudSDKException e) {
            log.error("文本内容安全检测失败：{}", e.getMessage(), e);
            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR, "文本内容安全检测失败：" + e.getMessage());
        }
    }
}

