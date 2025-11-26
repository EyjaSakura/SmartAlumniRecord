package com.szu.alumni.framework.feign.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szu.alumni.framework.base.exception.BaseException;
import com.szu.alumni.framework.base.response.Result;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Feign错误解码器
 * 用于将HTTP错误响应转换为业务异常
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultErrorDecoder = new Default();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        try {
            // 读取响应体
            if (response.body() != null) {
                InputStream inputStream = response.body().asInputStream();
                String body = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                
                log.error("Feign调用失败: method={}, status={}, body={}", 
                        methodKey, response.status(), body);

                // 尝试解析为统一响应格式
                try {
                    Result<?> result = objectMapper.readValue(body, Result.class);
                    // 如果是业务错误，抛出业务异常
                    if (result.getCode() != 200) {
                        return new BaseException(result.getCode(), result.getMessage());
                    }
                } catch (Exception e) {
                    log.warn("无法解析Feign错误响应为Result格式: {}", body);
                }

                // 根据HTTP状态码处理
                return switch (response.status()) {
                    case 400 -> new BaseException(400, "请求参数错误: " + body);
                    case 401 -> new BaseException(401, "未授权: " + body);
                    case 403 -> new BaseException(403, "无权限访问: " + body);
                    case 404 -> new BaseException(404, "请求的资源不存在: " + body);
                    case 500 -> new BaseException(500, "服务器内部错误: " + body);
                    case 503 -> new BaseException(503, "服务不可用: " + body);
                    default -> new BaseException(response.status(), "远程调用失败: " + body);
                };
            }
        } catch (IOException e) {
            log.error("读取Feign错误响应失败", e);
        }

        // 默认处理
        return defaultErrorDecoder.decode(methodKey, response);
    }
}

