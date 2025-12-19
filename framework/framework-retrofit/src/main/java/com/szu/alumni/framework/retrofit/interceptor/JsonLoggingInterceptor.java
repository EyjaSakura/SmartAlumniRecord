package com.szu.alumni.framework.retrofit.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.lianjiatech.retrofit.spring.boot.log.LoggingInterceptor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okhttp3.internal.http.HttpHeaders;
import okio.Buffer;
import okio.BufferedSource;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 自定义 JSON 格式日志拦截器
 * 
 * <p>功能说明：
 * <ul>
 *   <li>打印请求和响应的详细信息</li>
 *   <li>以 JSON 格式输出日志，便于日志系统采集和分析</li>
 *   <li>自动解析 JSON 请求体和响应体，避免转义字符</li>
 *   <li>支持限制日志大小，防止内存溢出</li>
 * </ul>
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
@Slf4j
public class JsonLoggingInterceptor extends LoggingInterceptor {

    private static final int MAX_LOG_LENGTH = 8 * 1024 * 1024; // 8MB
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonLoggingInterceptor() {
        super(null);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        long startNs = System.nanoTime();
        Request request = chain.request();

        // 构建请求日志
        RequestLog requestLog = buildRequestLog(request);

        Response response;
        try {
            response = chain.proceed(request);
        } catch (Exception e) {
            // 构建错误响应日志
            ResponseLog errorResponseLog = buildErrorResponseLog(e, startNs);
            logCompleteHttpLog(requestLog, errorResponseLog);
            throw e;
        }

        long tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);

        // 构建响应日志
        ResponseLog responseLog = buildResponseLog(response, tookMs);

        // 记录完整的 HTTP 日志
        logCompleteHttpLog(requestLog, responseLog);

        return response;
    }

    /**
     * 构建请求日志信息
     */
    private RequestLog buildRequestLog(Request request) {
        RequestLog requestLog = new RequestLog();
        requestLog.setMethod(request.method());
        requestLog.setUrl(request.url().toString());

        // 提取请求头
        Map<String, String> reqHeaders = new LinkedHashMap<>();
        for (String name : request.headers().names()) {
            reqHeaders.put(name, request.header(name));
        }
        requestLog.setHeaders(reqHeaders);

        // 提取请求体
        if (request.body() != null && isPlaintext(request.body().contentType())) {
            try {
                long contentLength = request.body().contentLength();
                
                if (contentLength == 0) {
                    requestLog.setBody("【请求体为空】");
                } else if (contentLength > MAX_LOG_LENGTH) {
                    requestLog.setBody("【请求体过大（" + contentLength + " 字节），已截断】");
                } else {
                    Buffer buffer = new Buffer();
                    request.body().writeTo(buffer);
                    Charset charset = request.body().contentType() != null
                            ? request.body().contentType().charset(StandardCharsets.UTF_8)
                            : StandardCharsets.UTF_8;
                    String requestBody = buffer.readString(charset);
                    requestLog.setBody(parseJsonOrReturnString(requestBody));
                }
            } catch (Exception e) {
                log.warn("读取请求体失败: {}", e.getMessage());
            }
        }

        return requestLog;
    }

    /**
     * 构建响应日志信息
     */
    private ResponseLog buildResponseLog(Response response, long tookMs) {
        ResponseLog responseLog = new ResponseLog();
        responseLog.setStatus(response.code());
        responseLog.setTimeMs(tookMs);

        // 提取响应头
        Map<String, String> respHeaders = new LinkedHashMap<>();
        for (String name : response.headers().names()) {
            respHeaders.put(name, response.header(name));
        }
        responseLog.setHeaders(respHeaders);

        // 提取响应体
        if (HttpHeaders.hasBody(response) && isPlaintext(response.body().contentType())) {
            try {
                ResponseBody responseBody = response.body();
                BufferedSource source = responseBody.source();
                source.request(Long.MAX_VALUE);
                Buffer buffer = source.getBuffer().clone();
                Charset charset = responseBody.contentType() != null
                        ? responseBody.contentType().charset(StandardCharsets.UTF_8)
                        : StandardCharsets.UTF_8;
                String respBody = buffer.readString(charset);
                responseLog.setBody(parseJsonOrReturnString(respBody));
            } catch (Exception e) {
                log.warn("读取响应体失败: {}", e.getMessage());
            }
        }

        return responseLog;
    }

    /**
     * 构建错误响应日志
     */
    private ResponseLog buildErrorResponseLog(Exception e, long startNs) {
        ResponseLog errorResponseLog = new ResponseLog();
        errorResponseLog.setStatus(599); // 自定义错误码
        errorResponseLog.setTimeMs(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs));
        errorResponseLog.setHeaders(new LinkedHashMap<>());
        errorResponseLog.setBody("错误信息: " + e.getMessage());
        return errorResponseLog;
    }

    /**
     * 记录完整的 HTTP 日志
     */
    private void logCompleteHttpLog(RequestLog requestLog, ResponseLog responseLog) {
        try {
            HttpLog completeHttpLog = new HttpLog();
            completeHttpLog.setRequest(requestLog);
            completeHttpLog.setResponse(responseLog);
            
            if (log.isInfoEnabled()) {
                log.info("HTTP_LOG: {}", objectMapper.writeValueAsString(completeHttpLog));
            }
        } catch (Exception e) {
            log.error("日志序列化失败: {}", e.getMessage());
        }
    }

    /**
     * 尝试解析 JSON，失败则返回原字符串
     */
    private Object parseJsonOrReturnString(String body) {
        if (body == null || body.isEmpty()) {
            return body;
        }
        
        String trimmed = body.trim();
        if (!((trimmed.startsWith("{") && trimmed.endsWith("}")) || 
              (trimmed.startsWith("[") && trimmed.endsWith("]")))) {
            return body;
        }
        
        try {
            return objectMapper.readValue(body, Object.class);
        } catch (Exception e) {
            return body;
        }
    }

    /**
     * 判断是否为纯文本内容类型
     */
    private boolean isPlaintext(MediaType mediaType) {
        if (mediaType == null) return false;

        String type = mediaType.type().toLowerCase();
        String subtype = mediaType.subtype().toLowerCase();

        if ("text".equals(type)) {
            return true;
        }

        if ("application".equals(type)) {
            return subtype.contains("json") ||
                    subtype.contains("xml") ||
                    subtype.contains("yaml") ||
                    subtype.contains("x-www-form-urlencoded");
        }

        return false;
    }

    // ===== 日志数据模型 =====
    
    @Data
    public static class HttpLog {
        private RequestLog request;
        private ResponseLog response;
    }

    @Data
    public static class RequestLog {
        private String method;
        private String url;
        private Map<String, String> headers;
        private Object body;
    }

    @Data
    public static class ResponseLog {
        private int status;
        private long timeMs;
        private Map<String, String> headers;
        private Object body;
    }
}

