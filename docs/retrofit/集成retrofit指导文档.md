# Retrofit 快速集成指南

本文档基于 `xingyao-flowx-tms-client` 项目总结，提供 Retrofit 在 Spring Boot 项目中的完整集成方案。

---

## 一、Maven 依赖配置

### 1.1 核心依赖

**方式一：在 BOM 中统一管理版本（推荐）**

在父 POM 的 `dependencyManagement` 中配置：

```xml
<properties>
    <retrofit.version>3.1.7</retrofit.version>
</properties>

<dependencyManagement>
    <dependencies>
        <!-- Retrofit Spring Boot Starter -->
        <dependency>
            <groupId>com.github.lianjiatech</groupId>
            <artifactId>retrofit-spring-boot-starter</artifactId>
            <version>${retrofit.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

**方式二：在模块中直接引入（不推荐）**

在模块的 `pom.xml` 中配置：

```xml
<dependencies>
    <!-- Retrofit Spring Boot Starter（已包含 OkHttp 和 Jackson 转换器） -->
    <dependency>
        <groupId>com.github.lianjiatech</groupId>
        <artifactId>retrofit-spring-boot-starter</artifactId>
        <version>3.1.7</version>
    </dependency>
</dependencies>
```

> **说明**：`retrofit-spring-boot-starter` 已经包含了以下依赖，无需单独引入：
> - `retrofit2:retrofit`：Retrofit 核心库
> - `retrofit2:converter-jackson`：Jackson JSON 转换器
> - `okhttp3:okhttp`：OkHttp HTTP 客户端
> - Spring Boot 自动配置支持

### 1.2 可选依赖

根据实际业务需求，可能需要引入以下依赖：

```xml
<!-- Apache Commons BeanUtils（用于 Bean 操作工具） -->
<dependency>
    <groupId>commons-beanutils</groupId>
    <artifactId>commons-beanutils</artifactId>
    <version>1.9.4</version>
</dependency>

<!-- Google Guava（用于限流、缓存等工具） -->
<dependency>
    <groupId>com.google.guava</groupId>
    <artifactId>guava</artifactId>
    <version>32.1.3-jre</version>
</dependency>
```

> **提示**：在实际项目中，建议在 BOM 中统一管理这些依赖的版本，避免版本冲突。

### 1.3 完整的模块依赖示例

以 `xingyao-flowx-tms-client` 模块为例，实际的 `pom.xml` 配置：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.xingyao</groupId>
        <artifactId>xingyao-flowx-component</artifactId>
        <version>${revision}</version>
    </parent>

    <artifactId>xingyao-flowx-tms-client</artifactId>
    <packaging>jar</packaging>

    <dependencies>
        <!-- Retrofit Spring Boot Starter（版本由父 POM 管理） -->
        <dependency>
            <groupId>com.github.lianjiatech</groupId>
            <artifactId>retrofit-spring-boot-starter</artifactId>
        </dependency>
        
        <!-- Apache Commons BeanUtils -->
        <dependency>
            <groupId>commons-beanutils</groupId>
            <artifactId>commons-beanutils</artifactId>
        </dependency>
        
        <!-- 项目内部模块依赖 -->
        <dependency>
            <groupId>com.xingyao</groupId>
            <artifactId>xingyao-flowx-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.xingyao</groupId>
            <artifactId>xingyao-flowx-transform</artifactId>
        </dependency>
    </dependencies>
</project>
```

> **最佳实践**：
> 1. 版本号统一在父 POM 或 BOM 中管理
> 2. 子模块只声明依赖，不指定版本号
> 3. 这样可以确保整个项目的依赖版本一致性

---

## 二、Nacos 配置

### 2.1 全局 Retrofit 配置

```yaml
retrofit:
  # ====================================
  # 全局转换器工厂
  # ====================================
  global-converter-factories:
    - retrofit2.converter.jackson.JacksonConverterFactory

  # ====================================
  # 全局调用适配器工厂
  # ====================================
  global-call-adapter-factories:
    - com.github.lianjiatech.retrofit.spring.boot.core.BodyCallAdapterFactory
    - com.github.lianjiatech.retrofit.spring.boot.core.ResponseCallAdapterFactory

  # ====================================
  # 全局日志配置 - 请求响应打印
  # ====================================
  global-log:
    # 启用日志打印
    enable: true
    # 日志级别：trace < debug < info < warn < error
    # 建议使用 info 或 debug 级别来查看请求响应详情
    log-level: info
    # 日志策略：
    # - none: 不打印任何日志
    # - basic: 打印请求行和响应行
    # - headers: 打印请求行、响应行、请求头、响应头
    # - body: 打印完整的请求和响应内容（包括请求体和响应体）
    log-strategy: body
    # 聚合控制台日志输出 - 将请求信息聚合成一条日志，响应信息聚合成一条日志
    aggregate-console-log: true
    # 禁用空响应日志（避免无用的日志输出）
    disable-void-log: true
    # 日志输出格式控制
    # 将请求的所有信息（方法、URL、请求头、请求体）聚合成一条完整的日志
    # 将响应的所有信息（状态码、响应头、响应体）聚合成一条完整的日志
    log-format: aggregate
    # 排除敏感字段（可选配置）
    exclude-headers:
      - Authorization
      - X-Token
      - token

  # ====================================
  # 全局重试配置
  # ====================================
  global-retry:
    # 启用重试
    enable: true
    # 重试间隔时间（毫秒）
    interval-ms: 1000
    # 最大重试次数
    max-retries: 2
    # 重试规则
    retry-rules:
      - response_status_not_2xx
      - occur_io_exception
    # 重试拦截器
    retry-interceptor: com.github.lianjiatech.retrofit.spring.boot.retry.DefaultRetryInterceptor

  # ====================================
  # 全局超时配置
  # ====================================
  global-timeout:
    # 读取超时（毫秒）
    read-timeout-ms: 60000
    # 写入超时（毫秒）
    write-timeout-ms: 60000
    # 连接超时（毫秒）
    connect-timeout-ms: 60000
    # 调用超时（毫秒，0 表示无限制）
    call-timeout-ms: 0
```

### 2.2 业务配置（动态 BaseUrl 示例）

```yaml
# TMS 供应商配置（示例）
tms:
  baseurl:
    yi_di_da:
      yi_di_da: https://xtl.itdida.com
      yi_di_da_test: https://test.itdida.com
    bao_tong_da:
      bao_tong_da: https://api.baotongda.com
```

---

## 三、Spring Boot 自动配置类

### 3.1 自动配置类

**路径**: `src/main/java/com/example/config/RetrofitAutoConfiguration.java`

```java
package com.example.config;

import com.github.lianjiatech.retrofit.spring.boot.config.RetrofitAutoConfiguration;
import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitScan;
import com.github.lianjiatech.retrofit.spring.boot.log.LoggingInterceptor;
import com.example.interceptor.JsonLoggingInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Retrofit 自动配置类
 * 
 * 功能：
 * 1. 扫描 Retrofit 客户端接口
 * 2. 注册自定义日志拦截器
 * 3. 自动装配相关组件
 */
@Configuration
@AutoConfiguration
@ComponentScan(basePackages = {
        "com.example.retrofit",      // Retrofit 客户端包
        "com.example.component",      // 组件包
        "com.example.config"          // 配置包
})
@AutoConfigureBefore(RetrofitAutoConfiguration.class)
@RetrofitScan("com.example.retrofit")  // 扫描 Retrofit 接口
@Slf4j
public class RetrofitAutoConfiguration {

    public RetrofitAutoConfiguration() {
        log.info("RetrofitAutoConfiguration 初始化");
    }

    /**
     * 注册自定义日志拦截器
     * 使用 @Primary 确保优先使用自定义实现
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean
    public LoggingInterceptor retrofitLoggingInterceptor() {
        log.info("注册自定义日志拦截器: JsonLoggingInterceptor");
        return new JsonLoggingInterceptor();
    }
}
```

### 3.2 Spring Boot 自动装配

**路径**: `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

```text
com.example.config.RetrofitAutoConfiguration
```

---

## 四、Retrofit 客户端定义

### 4.1 HTTP 客户端接口

**路径**: `src/main/java/com/example/retrofit/YiDiDaHttpClient.java`

```java
package com.example.retrofit;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.github.lianjiatech.retrofit.spring.boot.interceptor.Intercept;
import com.example.model.request.CreateOrderRequest;
import com.example.model.response.CommonResponse;
import com.example.model.response.CreateOrderResponse;
import com.example.interceptor.DynamicBaseUrlInterceptor;
import com.example.interceptor.ContentTypeInterceptor;
import retrofit2.http.*;

import java.util.List;

import static com.example.constants.Constants.BASE_URL_HEADER;

/**
 * 易抵达 HTTP 客户端接口
 * 
 * 说明：
 * 1. @RetrofitClient：指定客户端的 baseUrl（支持占位符）
 * 2. @Intercept：添加拦截器（支持路径匹配、排除）
 * 3. 直接返回响应对象（阻塞调用），也支持 Call<T> 异步调用
 */
@RetrofitClient(baseUrl = "${tms.baseurl.yi_di_da.yi_di_da:https://xtl.itdida.com}")
@Intercept(handler = DynamicBaseUrlInterceptor.class, exclude = "/api/test/**")
@Intercept(handler = ContentTypeInterceptor.class, exclude = "/api/test/**")
public interface YiDiDaHttpClient {

    /**
     * 登录接口（Form 表单提交）
     * 
     * @FormUrlEncoded 会自动设置 Content-Type: application/x-www-form-urlencoded
     * 
     * @param username 用户名
     * @param password 密码
     * @param baseUrl 动态 BaseUrl（通过自定义 Header 传递）
     * @return 登录响应
     */
    @FormUrlEncoded
    @POST("itdida-api/login")
    CommonResponse<String> login(
            @Field("username") String username,
            @Field("password") String password,
            @Header(BASE_URL_HEADER) String baseUrl);

    /**
     * 创建运单（JSON 请求体）
     * 
     * @Headers 手动设置 Content-Type
     * @Body 会自动序列化为 JSON
     * 
     * @param requestList 运单请求列表
     * @param token 访问令牌
     * @param baseUrl 动态 BaseUrl
     * @return 创建运单响应列表
     */
    @POST("itdida-api/yundans")
    @Headers("Content-Type: application/json")
    CommonResponse<List<CreateOrderResponse>> createOrder(
            @Body List<CreateOrderRequest> requestList,
            @Header("Authorization") String token,
            @Header(BASE_URL_HEADER) String baseUrl);

    /**
     * 查询运单轨迹（GET 请求）
     * 
     * @Query 会自动拼接到 URL 查询参数
     * 
     * @param no 运单号（多个以逗号分割）
     * @param token 访问令牌
     * @param baseUrl 动态 BaseUrl
     * @return 运单轨迹列表
     */
    @GET("itdida-api/queryTracks")
    CommonResponse<List<TrackResponse>> queryOrderTrack(
            @Query("no") String no,
            @Header("Authorization") String token,
            @Header(BASE_URL_HEADER) String baseUrl);
}
```

### 4.2 业务客户端封装

**路径**: `src/main/java/com/example/client/YiDiDaClient.java`

```java
package com.example.client;

import com.example.model.response.CommonResponse;
import com.example.model.response.Response;
import com.example.retrofit.YiDiDaHttpClient;
import com.example.component.BaseUrlComponent;
import com.example.adapter.ResponseCodeAdapter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Supplier;

/**
 * 易抵达业务客户端
 * 
 * 功能：
 * 1. 封装 HTTP 调用
 * 2. 统一异常处理
 * 3. 响应码适配
 * 4. 业务逻辑处理
 */
@Slf4j
@Component
public class YiDiDaClient {

    @Resource
    private YiDiDaHttpClient yiDiDaHttpClient;
    
    @Resource
    private ResponseCodeAdapter responseCodeAdapter;
    
    @Resource
    private BaseUrlComponent baseUrlComponent;

    /**
     * 登录
     * 
     * @param username 用户名
     * @param password 密码
     * @param tmsCode TMS 编码
     * @return 标准响应对象
     */
    public Response<String> login(String username, String password, String tmsCode) {
        return execute(() -> 
            yiDiDaHttpClient.login(username, password, baseUrlComponent.getBaseUrl(tmsCode))
        );
    }

    /**
     * 创建运单
     * 
     * @param requestList 运单请求列表
     * @param token 访问令牌
     * @param tmsCode TMS 编码
     * @return 标准响应对象
     */
    public Response<List<CreateOrderResponse>> createOrder(
            List<CreateOrderRequest> requestList, String token, String tmsCode) {
        return execute(() -> 
            yiDiDaHttpClient.createOrder(requestList, token, baseUrlComponent.getBaseUrl(tmsCode))
        );
    }

    /**
     * 执行器 - 统一处理 HTTP 调用
     * 
     * 功能：
     * 1. 执行 HTTP 调用
     * 2. 校验响应不为空
     * 3. 适配响应码为系统标准格式
     * 
     * @param supplier HTTP 调用
     * @param <T> 业务数据类型
     * @return 标准响应对象
     */
    private <T> Response<T> execute(Supplier<CommonResponse<T>> supplier) {
        CommonResponse<T> response = supplier.get();
        
        // 响应为空校验
        if (response == null) {
            throw new RuntimeException("远程响应为空");
        }
        
        // 适配响应码（将第三方响应码转换为系统标准响应码）
        return responseCodeAdapter.adapt(
                "YI_DI_DA",                    // 平台编码
                String.valueOf(response.getStatusCode()),  // 第三方响应码
                response.getMessage(),          // 响应消息
                response.getData()              // 业务数据
        );
    }
}
```

---

## 五、拦截器实现

### 5.1 动态 BaseUrl 拦截器

**路径**: `src/main/java/com/example/interceptor/DynamicBaseUrlInterceptor.java`

```java
package com.example.interceptor;

import com.github.lianjiatech.retrofit.spring.boot.interceptor.BasePathMatchInterceptor;
import okhttp3.*;

import java.io.IOException;

import static com.example.constants.Constants.BASE_URL_HEADER;

/**
 * 动态 BaseUrl 拦截器
 * 
 * 功能：
 * 根据请求头中的 BASE_URL_HEADER 动态替换请求的 BaseUrl
 * 
 * 使用场景：
 * 1. 同一个接口需要调用多个不同的服务地址
 * 2. 根据租户动态切换 API 地址
 * 3. 开发/测试/生产环境动态切换
 */
public class DynamicBaseUrlInterceptor extends BasePathMatchInterceptor {

    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        String baseUrl = originalRequest.header(BASE_URL_HEADER);

        // 如果请求头中包含动态 BaseUrl，则替换
        if (baseUrl != null) {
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
                        .removeHeader(BASE_URL_HEADER)  // 移除自定义 Header，防止泄露
                        .build();

                return chain.proceed(newRequest);
            }
        }

        return chain.proceed(originalRequest);
    }
}
```

### 5.2 Content-Type 修复拦截器

**路径**: `src/main/java/com/example/interceptor/ContentTypeInterceptor.java`

```java
package com.example.interceptor;

import com.github.lianjiatech.retrofit.spring.boot.interceptor.BasePathMatchInterceptor;
import okhttp3.MediaType;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;

/**
 * Content-Type 修复拦截器
 * 
 * 问题背景：
 * 某些第三方接口响应缺少 Content-Type 头，导致 Retrofit 的 Jackson 转换器
 * 无法识别响应格式，从而无法正确反序列化响应体。
 * 
 * 解决方案：
 * 为所有缺少 Content-Type 的响应自动添加 application/json 类型。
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
```

### 5.3 认证签名拦截器

**路径**: `src/main/java/com/example/interceptor/AuthInterceptor.java`

```java
package com.example.interceptor;

import com.github.lianjiatech.retrofit.spring.boot.interceptor.BasePathMatchInterceptor;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * 认证签名拦截器
 * 
 * 功能：
 * 为请求自动添加认证签名相关的 Header
 * 
 * 签名算法：
 * sign = MD5(appId + timeStamps + guid + appSecret)
 */
public class AuthInterceptor extends BasePathMatchInterceptor {

    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // 1. 从原始请求头中获取 appId / appSecret
        String appId = originalRequest.header("appId");
        String appSecret = originalRequest.header("appSecret");

        if (appId == null || appSecret == null) {
            throw new IllegalArgumentException("请求头缺少 appId 或 appSecret");
        }

        // 2. 生成时间戳（毫秒）
        String timeStamps = String.valueOf(System.currentTimeMillis());

        // 3. 生成 GUID（UUID）
        String guid = UUID.randomUUID().toString();

        // 4. 生成签名： MD5(appId + timeStamps + guid + appSecret)
        String rawString = appId + timeStamps + guid + appSecret;
        String sign = generateMD5(rawString);

        // 5. 构造新的请求，添加签名相关的 Header
        Request newRequest = originalRequest.newBuilder()
                .addHeader("appId", appId)
                .addHeader("timeStamps", timeStamps)
                .addHeader("guid", guid)
                .addHeader("sign", sign)
                .removeHeader("appSecret")  // 移除敏感信息，防止泄露
                .build();

        return chain.proceed(newRequest);
    }

    /**
     * 生成 MD5 签名
     */
    private String generateMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 算法不存在", e);
        }
    }
}
```

### 5.4 自定义 JSON 日志拦截器

**路径**: `src/main/java/com/example/interceptor/JsonLoggingInterceptor.java`

```java
package com.example.interceptor;

import com.github.lianjiatech.retrofit.spring.boot.log.LoggingInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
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
 * 功能：
 * 1. 打印请求和响应的详细信息
 * 2. 以 JSON 格式输出日志
 * 3. 自动解析 JSON 请求体和响应体，避免转义字符
 * 4. 支持限制日志大小，防止内存溢出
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

        // ===== 构建请求日志 =====
        HttpLog.RequestLog requestLog = buildRequestLog(request);

        Response response;
        try {
            response = chain.proceed(request);
        } catch (Exception e) {
            // 构建错误响应日志
            HttpLog.ResponseLog errorResponseLog = buildErrorResponseLog(e, startNs);
            logCompleteHttpLog(requestLog, errorResponseLog);
            throw e;
        }

        long tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);

        // ===== 构建响应日志 =====
        HttpLog.ResponseLog responseLog = buildResponseLog(response, tookMs);

        // ===== 记录完整的 HTTP 日志 =====
        logCompleteHttpLog(requestLog, responseLog);

        return response;
    }

    /**
     * 构建请求日志信息
     */
    private HttpLog.RequestLog buildRequestLog(Request request) {
        HttpLog.RequestLog requestLog = new HttpLog.RequestLog();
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
    private HttpLog.ResponseLog buildResponseLog(Response response, long tookMs) {
        HttpLog.ResponseLog responseLog = new HttpLog.ResponseLog();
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
    private HttpLog.ResponseLog buildErrorResponseLog(Exception e, long startNs) {
        HttpLog.ResponseLog errorResponseLog = new HttpLog.ResponseLog();
        errorResponseLog.setStatus(599); // 自定义错误码
        errorResponseLog.setTimeMs(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs));
        errorResponseLog.setHeaders(new LinkedHashMap<>());
        errorResponseLog.setBody("错误信息: " + e.getMessage());
        return errorResponseLog;
    }

    /**
     * 记录完整的 HTTP 日志
     */
    private void logCompleteHttpLog(HttpLog.RequestLog requestLog, HttpLog.ResponseLog responseLog) {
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
    
    public static class HttpLog {
        private RequestLog request;
        private ResponseLog response;

        // getter/setter...
    }

    public static class RequestLog {
        private String method;
        private String url;
        private Map<String, String> headers;
        private Object body;

        // getter/setter...
    }

    public static class ResponseLog {
        private int status;
        private long timeMs;
        private Map<String, String> headers;
        private Object body;

        // getter/setter...
    }
}
```

---

## 六、配置类

### 6.1 动态 BaseUrl 配置类

**路径**: `src/main/java/com/example/config/BaseUrlProperties.java`

```java
package com.example.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * BaseUrl 配置类
 * 
 * 功能：
 * 1. 从配置中心读取多个供应商的 BaseUrl
 * 2. 支持动态刷新（@RefreshScope）
 * 3. 提供根据编码查询 BaseUrl 的方法
 */
@Slf4j
@Getter
@Setter
@Component
@RefreshScope
@ConfigurationProperties(prefix = "tms")
public class BaseUrlProperties {

    /**
     * key: 平台小写（如 yi_di_da）
     * value: Map<tmsCode小写, url>
     */
    private Map<String, Map<String, String>> baseurl;

    /**
     * key: tmsCode大写
     * value: url
     */
    private Map<String, String> tmsCodeUrlMap = new HashMap<>();

    @PostConstruct
    public void init() {
        if (baseurl == null || baseurl.isEmpty()) {
            log.warn("未配置任何 TMS BaseUrl");
            return;
        }

        // 将 tmsCode 转换为大写并存储到 tmsCodeUrlMap
        baseurl.forEach((platformKey, tmsMap) -> {
            if (tmsMap != null) {
                tmsMap.forEach((tmsCode, url) -> {
                    tmsCodeUrlMap.put(tmsCode.toUpperCase(), url);
                });
            }
        });

        log.info("BaseUrlProperties 初始化完成，共加载 {} 个 TMS 配置", tmsCodeUrlMap.size());
    }

    /**
     * 根据 tmsCode 获取 BaseUrl
     */
    public String getBaseUrl(String tmsCode) {
        return tmsCodeUrlMap.get(tmsCode.toUpperCase());
    }
}
```

### 6.2 BaseUrl 组件

**路径**: `src/main/java/com/example/component/BaseUrlComponent.java`

```java
package com.example.component;

import com.example.config.BaseUrlProperties;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * BaseUrl 组件
 * 
 * 功能：
 * 提供获取 BaseUrl 的统一入口
 */
@Slf4j
@Component
public class BaseUrlComponent {

    @Resource
    private BaseUrlProperties baseUrlProperties;

    /**
     * 根据 tmsCode 获取 BaseUrl
     * 
     * @param tmsCode TMS 编码
     * @return BaseUrl
     */
    public String getBaseUrl(String tmsCode) {
        String baseUrl = baseUrlProperties.getBaseUrl(tmsCode);
        if (baseUrl == null) {
            throw new IllegalArgumentException("未找到 tmsCode 对应的 BaseUrl: " + tmsCode);
        }
        return baseUrl;
    }
}
```

---

## 七、响应码适配器

### 7.1 响应码适配器

**路径**: `src/main/java/com/example/adapter/ResponseCodeAdapter.java`

```java
package com.example.adapter;

import com.example.model.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 响应码适配器
 * 
 * 功能：
 * 将第三方响应码转换为系统标准响应码
 */
@Slf4j
@Component
public class ResponseCodeAdapter {

    /**
     * 适配第三方响应码
     * 
     * @param platform 平台编码
     * @param code 第三方响应码
     * @param message 响应消息
     * @param data 业务数据
     * @param <T> 业务数据类型
     * @return 标准响应对象
     */
    public <T> Response<T> adapt(String platform, String code, String message, T data) {
        // 根据平台和响应码进行适配
        // 示例：易抵达平台的响应码 200 表示成功
        if ("YI_DI_DA".equals(platform) && "200".equals(code)) {
            return Response.success(data);
        }
        
        // 其他情况返回失败
        return Response.fail(code, message);
    }
}
```

---

## 八、使用示例

### 8.1 在 Service 中使用

```java
package com.example.service;

import com.example.client.YiDiDaClient;
import com.example.model.request.CreateOrderRequest;
import com.example.model.response.Response;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class OrderService {

    @Resource
    private YiDiDaClient yiDiDaClient;

    /**
     * 创建订单
     */
    public Response<List<CreateOrderResponse>> createOrder(
            List<CreateOrderRequest> requestList, String tmsCode) {
        // 1. 登录获取 token
        Response<String> loginResp = yiDiDaClient.login("username", "password", tmsCode);
        if (!loginResp.isSuccess()) {
            return Response.fail("登录失败");
        }
        String token = loginResp.getData();
        
        // 2. 创建订单
        return yiDiDaClient.createOrder(requestList, token, tmsCode);
    }
}
```

### 8.2 在 Controller 中使用

```java
package com.example.controller;

import com.example.model.request.CreateOrderRequest;
import com.example.model.response.Response;
import com.example.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public Response<List<CreateOrderResponse>> createOrder(
            @RequestBody List<CreateOrderRequest> requestList,
            @RequestParam String tmsCode) {
        return orderService.createOrder(requestList, tmsCode);
    }
}
```

---

## 九、常见问题

### 9.1 如何配置多个 BaseUrl？

在 Nacos 配置中心添加配置：

```yaml
tms:
  baseurl:
    platform1:
      code1: https://api1.example.com
      code2: https://api2.example.com
    platform2:
      code3: https://api3.example.com
```

### 9.2 如何自定义超时时间？

在 `@RetrofitClient` 注解中配置：

```java
@RetrofitClient(
    baseUrl = "https://api.example.com",
    connectTimeoutMs = 5000,
    readTimeoutMs = 30000,
    writeTimeoutMs = 30000
)
public interface MyHttpClient {
    // ...
}
```

### 9.3 如何启用异步调用？

将返回类型改为 `Call<T>`：

```java
@GET("api/user")
Call<User> getUser(@Query("id") Long id);
```

使用时：

```java
Call<User> call = myHttpClient.getUser(1L);
call.enqueue(new Callback<User>() {
    @Override
    public void onResponse(Call<User> call, retrofit2.Response<User> response) {
        // 处理响应
    }

    @Override
    public void onFailure(Call<User> call, Throwable t) {
        // 处理失败
    }
});
```

### 9.4 如何禁用某个拦截器？

使用 `@Intercept` 注解的 `exclude` 参数：

```java
@RetrofitClient(baseUrl = "https://api.example.com")
@Intercept(handler = DynamicBaseUrlInterceptor.class, exclude = "/api/test/**")
public interface MyHttpClient {
    // ...
}
```

### 9.5 如何添加全局请求头？

创建全局拦截器：

```java
public class GlobalHeaderInterceptor extends BaseGlobalInterceptor {
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request newRequest = chain.request().newBuilder()
                .addHeader("X-Custom-Header", "value")
                .build();
        return chain.proceed(newRequest);
    }
}
```

在配置类中注册：

```java
@Bean
public GlobalHeaderInterceptor globalHeaderInterceptor() {
    return new GlobalHeaderInterceptor();
}
```

---

## 十、总结

### 10.1 集成步骤清单

- [ ] 1. 添加 Maven 依赖
- [ ] 2. 配置 Nacos（全局配置 + 业务配置）
- [ ] 3. 创建自动配置类（AutoConfiguration）
- [ ] 4. 创建 Spring Boot 自动装配文件（AutoConfiguration.imports）
- [ ] 5. 定义 Retrofit 客户端接口（@RetrofitClient）
- [ ] 6. 实现业务客户端封装（统一异常处理、响应码适配）
- [ ] 7. 实现拦截器（动态 BaseUrl、认证签名、日志等）
- [ ] 8. 创建配置类（BaseUrl 配置）
- [ ] 9. 在 Service 中使用

### 10.2 核心要点

1. **依赖管理**: 使用 `retrofit-spring-boot-starter`，自动集成 Retrofit
2. **配置管理**: 使用 Nacos 配置中心，支持动态刷新
3. **拦截器**: 使用拦截器实现动态 BaseUrl、认证签名、日志等功能
4. **业务封装**: 将 HTTP 调用封装到业务客户端，统一处理异常和响应码
5. **响应码适配**: 将第三方响应码转换为系统标准响应码

### 10.3 最佳实践

1. **日志**: 使用自定义日志拦截器，以 JSON 格式输出，方便排查问题
2. **异常处理**: 在业务客户端统一处理异常，避免在 Service 层重复处理
3. **响应码**: 使用响应码适配器，统一第三方接口的响应格式
4. **动态 BaseUrl**: 使用自定义 Header 传递 BaseUrl，灵活切换服务地址
5. **敏感信息**: 在拦截器中移除敏感 Header，防止泄露

---

## 附录

### A.1 参考文档

- [Retrofit 官方文档](https://square.github.io/retrofit/)
- [retrofit-spring-boot-starter](https://github.com/LianjiaTech/retrofit-spring-boot-starter)
- [OkHttp 官方文档](https://square.github.io/okhttp/)

### A.2 常用注解

| 注解 | 说明 |
|-----|------|
| `@RetrofitClient` | 标记 Retrofit 客户端接口 |
| `@GET` | HTTP GET 请求 |
| `@POST` | HTTP POST 请求 |
| `@PUT` | HTTP PUT 请求 |
| `@DELETE` | HTTP DELETE 请求 |
| `@PATCH` | HTTP PATCH 请求 |
| `@HEAD` | HTTP HEAD 请求 |
| `@OPTIONS` | HTTP OPTIONS 请求 |
| `@Query` | URL 查询参数 |
| `@QueryMap` | URL 查询参数（Map 形式） |
| `@Path` | URL 路径参数 |
| `@Body` | 请求体（自动序列化为 JSON） |
| `@Field` | Form 表单字段 |
| `@FieldMap` | Form 表单字段（Map 形式） |
| `@FormUrlEncoded` | 标记 Form 表单请求 |
| `@Header` | 请求头 |
| `@Headers` | 静态请求头 |
| `@HeaderMap` | 请求头（Map 形式） |
| `@Multipart` | 标记 Multipart 请求 |
| `@Part` | Multipart 请求的部分 |
| `@PartMap` | Multipart 请求的部分（Map 形式） |
| `@Url` | 动态 URL |
| `@Streaming` | 流式响应 |
| `@Intercept` | 添加拦截器 |

### A.3 常用拦截器类型

| 拦截器类型 | 说明 | 使用场景 |
|----------|------|---------|
| `BaseGlobalInterceptor` | 全局拦截器基类 | 全局请求头、全局认证 |
| `BasePathMatchInterceptor` | 路径匹配拦截器基类 | 针对特定路径的拦截 |
| `LoggingInterceptor` | 日志拦截器 | 打印请求和响应日志 |
| 自定义拦截器 | 继承上述基类 | 动态 BaseUrl、签名认证等 |

### A.4 配置项说明

#### Retrofit 全局配置

| 配置项 | 类型 | 默认值 | 说明 |
|-------|------|-------|------|
| `retrofit.global-converter-factories` | List | - | 全局转换器工厂 |
| `retrofit.global-call-adapter-factories` | List | - | 全局调用适配器工厂 |
| `retrofit.global-log.enable` | Boolean | true | 是否启用日志 |
| `retrofit.global-log.log-level` | String | info | 日志级别 |
| `retrofit.global-log.log-strategy` | String | body | 日志策略 |
| `retrofit.global-retry.enable` | Boolean | false | 是否启用重试 |
| `retrofit.global-retry.max-retries` | Integer | 2 | 最大重试次数 |
| `retrofit.global-retry.interval-ms` | Long | 1000 | 重试间隔（毫秒） |
| `retrofit.global-timeout.connect-timeout-ms` | Long | 10000 | 连接超时（毫秒） |
| `retrofit.global-timeout.read-timeout-ms` | Long | 10000 | 读取超时（毫秒） |
| `retrofit.global-timeout.write-timeout-ms` | Long | 10000 | 写入超时（毫秒） |
| `retrofit.global-timeout.call-timeout-ms` | Long | 0 | 调用超时（毫秒） |

#### @RetrofitClient 注解参数

| 参数 | 类型 | 默认值 | 说明 |
|-----|------|-------|------|
| `baseUrl` | String | - | 基础 URL（必填，支持占位符） |
| `connectTimeoutMs` | Long | 10000 | 连接超时（毫秒） |
| `readTimeoutMs` | Long | 10000 | 读取超时（毫秒） |
| `writeTimeoutMs` | Long | 10000 | 写入超时（毫秒） |
| `callTimeoutMs` | Long | 0 | 调用超时（毫秒） |
| `enableLog` | Boolean | true | 是否启用日志 |
| `logLevel` | String | info | 日志级别 |
| `logStrategy` | String | body | 日志策略 |
| `retryOnConnectionFailure` | Boolean | true | 连接失败时是否重试 |

### A.5 响应码映射示例

```java
/**
 * 响应码映射配置
 */
@Component
public class ResponseCodeMapping {
    
    private static final Map<String, Map<String, String>> CODE_MAPPING = new HashMap<>();
    
    static {
        // 易抵达平台响应码映射
        Map<String, String> yiDiDaMapping = new HashMap<>();
        yiDiDaMapping.put("200", "SUCCESS");          // 成功
        yiDiDaMapping.put("401", "UNAUTHORIZED");     // 未授权
        yiDiDaMapping.put("403", "FORBIDDEN");        // 禁止访问
        yiDiDaMapping.put("404", "NOT_FOUND");        // 未找到
        yiDiDaMapping.put("500", "INTERNAL_ERROR");   // 内部错误
        CODE_MAPPING.put("YI_DI_DA", yiDiDaMapping);
        
        // 其他平台响应码映射...
    }
    
    public String getSystemCode(String platform, String thirdPartyCode) {
        return CODE_MAPPING.getOrDefault(platform, new HashMap<>())
                .getOrDefault(thirdPartyCode, "UNKNOWN_ERROR");
    }
}
```

### A.6 完整项目结构示例

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── example/
│   │           ├── adapter/                    # 适配器
│   │           │   └── ResponseCodeAdapter.java
│   │           ├── client/                     # 业务客户端
│   │           │   └── YiDiDaClient.java
│   │           ├── component/                  # 组件
│   │           │   └── BaseUrlComponent.java
│   │           ├── config/                     # 配置类
│   │           │   ├── BaseUrlProperties.java
│   │           │   └── RetrofitAutoConfiguration.java
│   │           ├── constants/                  # 常量
│   │           │   └── Constants.java
│   │           ├── interceptor/                # 拦截器
│   │           │   ├── AuthInterceptor.java
│   │           │   ├── ContentTypeInterceptor.java
│   │           │   ├── DynamicBaseUrlInterceptor.java
│   │           │   └── JsonLoggingInterceptor.java
│   │           ├── model/                      # 数据模型
│   │           │   ├── request/
│   │           │   │   └── CreateOrderRequest.java
│   │           │   └── response/
│   │           │       ├── CommonResponse.java
│   │           │       └── CreateOrderResponse.java
│   │           ├── retrofit/                   # Retrofit 接口
│   │           │   └── YiDiDaHttpClient.java
│   │           └── service/                    # 业务服务
│   │               └── OrderService.java
│   └── resources/
│       ├── META-INF/
│       │   └── spring/
│       │       └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
│       └── application.yml
└── test/
    └── java/
        └── com/
            └── example/
                └── client/
                    └── YiDiDaClientTest.java
```

### A.7 单元测试示例

```java
package com.example.client;

import com.example.model.request.CreateOrderRequest;
import com.example.model.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * YiDiDaClient 单元测试
 */
@SpringBootTest
class YiDiDaClientTest {

    @Autowired
    private YiDiDaClient yiDiDaClient;

    @Test
    void testLogin() {
        Response<String> response = yiDiDaClient.login(
                "testuser", 
                "testpassword", 
                "YI_DI_DA_TEST"
        );
        
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }

    @Test
    void testCreateOrder() {
        // 1. 登录获取 token
        Response<String> loginResp = yiDiDaClient.login(
                "testuser", 
                "testpassword", 
                "YI_DI_DA_TEST"
        );
        assertTrue(loginResp.isSuccess());
        String token = loginResp.getData();
        
        // 2. 创建订单
        CreateOrderRequest request = new CreateOrderRequest();
        request.setOrderNo("TEST001");
        request.setReceiverName("张三");
        request.setReceiverPhone("13800138000");
        
        Response<List<CreateOrderResponse>> createResp = 
                yiDiDaClient.createOrder(Arrays.asList(request), token, "YI_DI_DA_TEST");
        
        assertNotNull(createResp);
        assertTrue(createResp.isSuccess());
        assertNotNull(createResp.getData());
    }
}
```

### A.8 常见错误及解决方案

| 错误 | 原因 | 解决方案 |
|-----|------|---------|
| `ConnectException: Connection refused` | 目标服务不可达 | 检查 BaseUrl 配置，确认服务是否启动 |
| `SocketTimeoutException: Read timed out` | 读取超时 | 增加 `read-timeout-ms` 配置 |
| `JsonParseException: Unexpected character` | JSON 解析失败 | 检查响应体格式，使用 ContentTypeInterceptor |
| `IllegalArgumentException: baseUrl must end in /` | BaseUrl 格式错误 | 确保 BaseUrl 以 `/` 结尾 |
| `NoSuchBeanDefinitionException` | 未扫描到 Retrofit 接口 | 检查 `@RetrofitScan` 包路径配置 |
| `Converter not found` | 未配置转换器 | 添加 Jackson 转换器依赖和配置 |
| `Header value is null` | 请求头值为 null | 添加 null 值校验或使用默认值 |

### A.9 性能优化建议

#### 1. 连接池优化

```java
@Bean
public OkHttpClient okHttpClient() {
    return new OkHttpClient.Builder()
            .connectionPool(new ConnectionPool(20, 5, TimeUnit.MINUTES))
            .build();
}
```

#### 2. 缓存配置

```java
@Bean
public OkHttpClient okHttpClient() {
    Cache cache = new Cache(new File("cache"), 10 * 1024 * 1024); // 10MB
    return new OkHttpClient.Builder()
            .cache(cache)
            .build();
}
```

#### 3. 压缩配置

```java
public class GzipInterceptor extends BaseGlobalInterceptor {
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request newRequest = chain.request().newBuilder()
                .addHeader("Accept-Encoding", "gzip")
                .build();
        return chain.proceed(newRequest);
    }
}
```

#### 4. 异步调用优化

```java
// 使用 CompletableFuture 包装异步调用
public CompletableFuture<Response<User>> getUserAsync(Long id) {
    return CompletableFuture.supplyAsync(() -> {
        try {
            return httpClient.getUser(id).execute().body();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    });
}
```

### A.10 安全建议

#### 1. 敏感信息加密

```java
public class SensitiveInterceptor extends BasePathMatchInterceptor {
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        String password = originalRequest.header("password");
        
        if (password != null) {
            // 加密密码
            String encryptedPassword = encrypt(password);
            Request newRequest = originalRequest.newBuilder()
                    .removeHeader("password")
                    .addHeader("encrypted-password", encryptedPassword)
                    .build();
            return chain.proceed(newRequest);
        }
        
        return chain.proceed(originalRequest);
    }
    
    private String encrypt(String data) {
        // 实现加密逻辑
        return data;
    }
}
```

#### 2. HTTPS 证书校验

```java
@Bean
public OkHttpClient okHttpClient() {
    return new OkHttpClient.Builder()
            .hostnameVerifier((hostname, session) -> {
                // 生产环境必须进行严格的证书校验
                return hostname.equals("api.example.com");
            })
            .build();
}
```

#### 3. 请求签名验证

```java
public class SignatureInterceptor extends BasePathMatchInterceptor {
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        // 生成签名
        String timestamp = String.valueOf(System.currentTimeMillis());
        String nonce = UUID.randomUUID().toString();
        String signature = generateSignature(originalRequest, timestamp, nonce);
        
        Request newRequest = originalRequest.newBuilder()
                .addHeader("timestamp", timestamp)
                .addHeader("nonce", nonce)
                .addHeader("signature", signature)
                .build();
        
        return chain.proceed(newRequest);
    }
    
    private String generateSignature(Request request, String timestamp, String nonce) {
        // 实现签名逻辑
        return "signature";
    }
}
```

---

## 十一、高级特性

### 11.1 动态代理与自定义行为

```java
/**
 * 自定义 Retrofit 调用适配器
 */
public class CustomCallAdapterFactory extends CallAdapter.Factory {
    @Override
    public CallAdapter<?, ?> get(Type returnType, Annotation[] annotations, Retrofit retrofit) {
        // 自定义调用适配器逻辑
        return new CallAdapter<Object, Object>() {
            @Override
            public Type responseType() {
                return returnType;
            }

            @Override
            public Object adapt(Call<Object> call) {
                try {
                    retrofit2.Response<Object> response = call.execute();
                    return response.body();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        };
    }
}
```

### 11.2 多租户支持

```java
/**
 * 多租户 BaseUrl 拦截器
 */
public class MultiTenantInterceptor extends BasePathMatchInterceptor {
    
    @Resource
    private TenantContext tenantContext;
    
    @Resource
    private BaseUrlProperties baseUrlProperties;
    
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        // 获取当前租户
        String tenantId = tenantContext.getCurrentTenantId();
        
        // 根据租户获取对应的 BaseUrl
        String baseUrl = baseUrlProperties.getBaseUrlByTenant(tenantId);
        
        if (baseUrl != null) {
            HttpUrl newUrl = HttpUrl.parse(baseUrl).newBuilder()
                    .addEncodedPathSegments(originalRequest.url().encodedPath().substring(1))
                    .encodedQuery(originalRequest.url().encodedQuery())
                    .build();
            
            Request newRequest = originalRequest.newBuilder()
                    .url(newUrl)
                    .addHeader("X-Tenant-Id", tenantId)
                    .build();
            
            return chain.proceed(newRequest);
        }
        
        return chain.proceed(originalRequest);
    }
}
```

### 11.3 熔断降级

```java
/**
 * 熔断降级拦截器（集成 Resilience4j）
 */
@Component
public class CircuitBreakerInterceptor extends BasePathMatchInterceptor {
    
    private final CircuitBreaker circuitBreaker;
    
    public CircuitBreakerInterceptor() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMillis(1000))
                .slidingWindowSize(10)
                .build();
        
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
        this.circuitBreaker = registry.circuitBreaker("retrofit-client");
    }
    
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        try {
            return circuitBreaker.executeSupplier(() -> {
                try {
                    return chain.proceed(chain.request());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            throw new IOException("熔断器触发", e);
        }
    }
}
```

### 11.4 请求限流

```java
/**
 * 请求限流拦截器（基于 Guava RateLimiter）
 */
public class RateLimitInterceptor extends BasePathMatchInterceptor {
    
    private final RateLimiter rateLimiter;
    
    public RateLimitInterceptor(double permitsPerSecond) {
        this.rateLimiter = RateLimiter.create(permitsPerSecond);
    }
    
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        // 尝试获取令牌，最多等待 1 秒
        if (!rateLimiter.tryAcquire(1, TimeUnit.SECONDS)) {
            throw new IOException("请求限流，请稍后重试");
        }
        
        return chain.proceed(chain.request());
    }
}
```

---

## 十二、监控与告警

### 12.1 指标收集

```java
/**
 * 指标收集拦截器（集成 Micrometer）
 */
@Component
public class MetricsInterceptor extends BasePathMatchInterceptor {
    
    @Resource
    private MeterRegistry meterRegistry;
    
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        long startTime = System.currentTimeMillis();
        Request request = chain.request();
        String method = request.method();
        String path = request.url().encodedPath();
        
        try {
            Response response = chain.proceed(request);
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录请求次数
            meterRegistry.counter("retrofit.requests.total", 
                    "method", method, 
                    "path", path, 
                    "status", String.valueOf(response.code())
            ).increment();
            
            // 记录请求耗时
            meterRegistry.timer("retrofit.requests.duration", 
                    "method", method, 
                    "path", path
            ).record(duration, TimeUnit.MILLISECONDS);
            
            return response;
        } catch (IOException e) {
            // 记录失败次数
            meterRegistry.counter("retrofit.requests.errors", 
                    "method", method, 
                    "path", path
            ).increment();
            throw e;
        }
    }
}
```

### 12.2 链路追踪

```java
/**
 * 链路追踪拦截器（集成 Sleuth）
 */
@Component
public class TracingInterceptor extends BasePathMatchInterceptor {
    
    @Resource
    private Tracer tracer;
    
    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Span span = tracer.nextSpan().name("retrofit-call").start();
        
        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
            Request request = chain.request();
            
            // 添加追踪信息到请求头
            Request newRequest = request.newBuilder()
                    .addHeader("X-B3-TraceId", span.context().traceId())
                    .addHeader("X-B3-SpanId", span.context().spanId())
                    .build();
            
            span.tag("http.method", request.method());
            span.tag("http.url", request.url().toString());
            
            Response response = chain.proceed(newRequest);
            span.tag("http.status_code", String.valueOf(response.code()));
            
            return response;
        } catch (IOException e) {
            span.tag("error", e.getMessage());
            throw e;
        } finally {
            span.end();
        }
    }
}
```

---

## 结语

本文档基于 `xingyao-flowx-tms-client` 项目实践，提供了一套完整的 Retrofit 集成方案。通过本文档，您可以快速在新项目中集成 Retrofit，并实现以下功能：

✅ **完整的 HTTP 客户端能力**
- 支持 RESTful API 调用
- 支持多种请求方式（GET、POST、PUT、DELETE 等）
- 支持 Form 表单、JSON、Multipart 等多种请求格式

✅ **强大的拦截器机制**
- 动态 BaseUrl 切换
- 认证签名自动添加
- 请求响应日志打印
- Content-Type 自动修复

✅ **灵活的配置管理**
- 支持 Nacos 配置中心
- 支持动态刷新
- 支持多环境配置

✅ **完善的异常处理**
- 统一异常处理
- 响应码适配
- 重试机制

✅ **企业级特性**
- 熔断降级
- 请求限流
- 指标监控
- 链路追踪

希望本文档能够帮助您快速集成 Retrofit，提升开发效率！

---

**文档版本**: v1.0  
**更新日期**: 2025-12-17  
**维护者**: FlowX Team

---

**© 2025 FlowX Team. All rights reserved.**