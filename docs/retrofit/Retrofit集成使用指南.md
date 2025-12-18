# Retrofit 集成使用指南

## 一、概述

本项目已成功集成 Retrofit HTTP 客户端框架，提供了完善的基础设施和业务组件支持。

### 模块说明

| 模块 | 说明 | 职责 |
|-----|------|------|
| `framework-retrofit` | Retrofit 基础框架 | 提供自动配置、拦截器等基础设施，不包含业务逻辑 |
| `component-retrofit` | Retrofit 业务组件 | 提供 BaseUrl 配置管理、响应码适配等业务功能 |
| `application-xxx` | 应用模块 | 定义具体的 HTTP 客户端，调用第三方接口 |

## 二、快速开始

### 2.1 添加依赖

在需要使用 Retrofit 的应用模块（如 `application-community`）的 `pom.xml` 中添加：

```xml
<dependencies>
    <!-- Retrofit 业务组件（已包含 framework-retrofit） -->
    <dependency>
        <groupId>com.szu.alumni</groupId>
        <artifactId>component-retrofit</artifactId>
    </dependency>
</dependencies>
```

### 2.2 添加配置

在 Nacos 配置中心或 `application.yml` 中添加全局配置：

```yaml
# Retrofit 全局配置
retrofit:
  # 全局转换器工厂
  global-converter-factories:
    - retrofit2.converter.jackson.JacksonConverterFactory

  # 全局调用适配器工厂
  global-call-adapter-factories:
    - com.github.lianjiatech.retrofit.spring.boot.core.BodyCallAdapterFactory
    - com.github.lianjiatech.retrofit.spring.boot.core.ResponseCallAdapterFactory

  # 全局日志配置
  global-log:
    enable: true
    log-level: info
    log-strategy: body
    aggregate-console-log: true
    disable-void-log: true

  # 全局重试配置
  global-retry:
    enable: true
    interval-ms: 1000
    max-retries: 2
    retry-rules:
      - response_status_not_2xx
      - occur_io_exception

  # 全局超时配置
  global-timeout:
    read-timeout-ms: 60000
    write-timeout-ms: 60000
    connect-timeout-ms: 10000
    call-timeout-ms: 0

  # BaseUrl 配置（支持多服务、多环境）
  baseurl:
    # 示例服务 A
    service_a:
      prod: https://api-a.example.com
      test: https://test-api-a.example.com
      dev: http://localhost:8080
    # 示例服务 B
    service_b:
      prod: https://api-b.example.com
      test: https://test-api-b.example.com
```

### 2.3 定义 HTTP 客户端

在应用模块中创建 HTTP 客户端接口（推荐路径：`application-xxx/src/main/java/com/szu/alumni/application/xxx/client/`）：

```java
package com.szu.alumni.application.community.client;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.szu.alumni.component.common.dto.UserRequest;
import com.szu.alumni.component.common.dto.UserResponse;
import retrofit2.http.*;

/**
 * 示例 HTTP 客户端
 */
@RetrofitClient(baseUrl = "${retrofit.baseurl.service_a.prod}")
public interface ExampleHttpClient {
    
    /**
     * GET 请求示例
     */
    @GET("/api/user/{id}")
    UserResponse getUser(@Path("id") Long id);
    
    /**
     * POST 请求示例（JSON）
     */
    @POST("/api/user")
    @Headers("Content-Type: application/json")
    UserResponse createUser(@Body UserRequest request);
    
    /**
     * POST 请求示例（Form 表单）
     */
    @FormUrlEncoded
    @POST("/api/login")
    String login(
            @Field("username") String username,
            @Field("password") String password);
    
    /**
     * PUT 请求示例
     */
    @PUT("/api/user/{id}")
    UserResponse updateUser(
            @Path("id") Long id,
            @Body UserRequest request);
    
    /**
     * DELETE 请求示例
     */
    @DELETE("/api/user/{id}")
    void deleteUser(@Path("id") Long id);
}
```

### 2.4 在 Service 中使用

```java
package com.szu.alumni.application.community.service;

import com.szu.alumni.application.community.client.ExampleHttpClient;
import com.szu.alumni.component.common.dto.UserRequest;
import com.szu.alumni.component.common.dto.UserResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {

    @Resource
    private ExampleHttpClient exampleHttpClient;

    /**
     * 获取用户信息
     */
    public UserResponse getUser(Long id) {
        try {
            return exampleHttpClient.getUser(id);
        } catch (Exception e) {
            log.error("获取用户信息失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取用户信息失败");
        }
    }

    /**
     * 创建用户
     */
    public UserResponse createUser(UserRequest request) {
        try {
            return exampleHttpClient.createUser(request);
        } catch (Exception e) {
            log.error("创建用户失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建用户失败");
        }
    }
}
```

## 三、高级功能

### 3.1 动态 BaseUrl

适用场景：同一接口需要根据业务场景调用不同的服务地址。

#### 步骤 1：客户端添加拦截器

```java
package com.szu.alumni.application.community.client;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.github.lianjiatech.retrofit.spring.boot.interceptor.Intercept;
import com.szu.alumni.framework.retrofit.interceptor.DynamicBaseUrlInterceptor;
import retrofit2.http.*;

import static com.szu.alumni.component.retrofit.constants.RetrofitConstants.DYNAMIC_BASE_URL_HEADER;

@RetrofitClient(baseUrl = "${retrofit.baseurl.service_a.prod}")
@Intercept(handler = DynamicBaseUrlInterceptor.class)
public interface DynamicExampleClient {
    
    @GET("/api/user/{id}")
    UserResponse getUser(
            @Path("id") Long id,
            @Header(DYNAMIC_BASE_URL_HEADER) String baseUrl);
}
```

#### 步骤 2：使用 BaseUrlComponent 获取动态 URL

```java
package com.szu.alumni.application.community.service;

import com.szu.alumni.application.community.client.DynamicExampleClient;
import com.szu.alumni.component.retrofit.component.BaseUrlComponent;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class DynamicUserService {

    @Resource
    private DynamicExampleClient dynamicExampleClient;
    
    @Resource
    private BaseUrlComponent baseUrlComponent;

    /**
     * 根据环境动态调用不同的服务地址
     */
    public UserResponse getUser(Long id, String env) {
        // 方式 1：使用服务和环境获取 BaseUrl
        String baseUrl = baseUrlComponent.getBaseUrl("service_a", env);
        
        // 方式 2：使用服务编码获取 BaseUrl
        // String baseUrl = baseUrlComponent.getBaseUrl("SERVICE_A_PROD");
        
        return dynamicExampleClient.getUser(id, baseUrl);
    }
}
```

### 3.2 自定义拦截器

#### 创建认证签名拦截器

```java
package com.szu.alumni.application.community.interceptor;

import com.github.lianjiatech.retrofit.spring.boot.interceptor.BasePathMatchInterceptor;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * 认证签名拦截器
 */
public class AuthSignInterceptor extends BasePathMatchInterceptor {

    @Override
    protected Response doIntercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // 获取 appId 和 appSecret（可从配置文件读取）
        String appId = "your_app_id";
        String appSecret = "your_app_secret";

        // 生成时间戳和随机数
        String timestamp = String.valueOf(System.currentTimeMillis());
        String nonce = UUID.randomUUID().toString();

        // 生成签名：MD5(appId + timestamp + nonce + appSecret)
        String sign = generateMD5(appId + timestamp + nonce + appSecret);

        // 构建新的请求，添加签名相关的 Header
        Request newRequest = originalRequest.newBuilder()
                .addHeader("appId", appId)
                .addHeader("timestamp", timestamp)
                .addHeader("nonce", nonce)
                .addHeader("sign", sign)
                .build();

        return chain.proceed(newRequest);
    }

    private String generateMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("MD5 生成失败", e);
        }
    }
}
```

#### 在客户端使用自定义拦截器

```java
@RetrofitClient(baseUrl = "${retrofit.baseurl.service_a.prod}")
@Intercept(handler = AuthSignInterceptor.class)
public interface SecureHttpClient {
    // 自动添加认证签名
}
```

### 3.3 响应码适配

#### 注册响应码映射

```java
package com.szu.alumni.application.community.config;

import com.szu.alumni.component.retrofit.adapter.ResponseCodeAdapter;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ResponseCodeMappingConfig {

    @Resource
    private ResponseCodeAdapter responseCodeAdapter;

    @PostConstruct
    public void init() {
        // 注册服务 A 的响应码映射
        Map<String, String> serviceAMapping = new HashMap<>();
        serviceAMapping.put("200", "SUCCESS");
        serviceAMapping.put("401", "UNAUTHORIZED");
        serviceAMapping.put("403", "FORBIDDEN");
        serviceAMapping.put("404", "NOT_FOUND");
        serviceAMapping.put("500", "INTERNAL_ERROR");
        responseCodeAdapter.registerMapping("SERVICE_A", serviceAMapping);

        // 注册服务 B 的响应码映射
        Map<String, String> serviceBMapping = new HashMap<>();
        serviceBMapping.put("0", "SUCCESS");
        serviceBMapping.put("-1", "ERROR");
        responseCodeAdapter.registerMapping("SERVICE_B", serviceBMapping);
    }
}
```

#### 在 Service 中使用

```java
@Service
public class UserService {

    @Resource
    private ExampleHttpClient exampleHttpClient;
    
    @Resource
    private ResponseCodeAdapter responseCodeAdapter;

    public void processUser() {
        // 调用第三方接口
        CommonResponse response = exampleHttpClient.someApi();
        
        // 适配响应码
        String systemCode = responseCodeAdapter.adapt("SERVICE_A", response.getCode());
        
        // 判断是否成功
        if (responseCodeAdapter.isSuccess("SERVICE_A", response.getCode())) {
            // 处理成功逻辑
        } else {
            // 处理失败逻辑
            throw new RuntimeException("调用失败: " + systemCode);
        }
    }
}
```

## 四、配置说明

### 4.1 全局配置项

| 配置项 | 默认值 | 说明 |
|-------|-------|------|
| `retrofit.global-log.enable` | true | 是否启用日志 |
| `retrofit.global-log.log-level` | info | 日志级别 |
| `retrofit.global-log.log-strategy` | body | 日志策略（none/basic/headers/body） |
| `retrofit.global-retry.enable` | false | 是否启用重试 |
| `retrofit.global-retry.max-retries` | 2 | 最大重试次数 |
| `retrofit.global-timeout.connect-timeout-ms` | 10000 | 连接超时（毫秒） |
| `retrofit.global-timeout.read-timeout-ms` | 60000 | 读取超时（毫秒） |
| `retrofit.global-timeout.write-timeout-ms` | 60000 | 写入超时（毫秒） |

### 4.2 客户端配置

可在 `@RetrofitClient` 注解中覆盖全局配置：

```java
@RetrofitClient(
    baseUrl = "${api.url}",
    connectTimeoutMs = 5000,     // 连接超时：5秒
    readTimeoutMs = 30000,        // 读取超时：30秒
    writeTimeoutMs = 30000,       // 写入超时：30秒
    enableLog = true,             // 启用日志
    logLevel = "info",            // 日志级别
    logStrategy = "body"          // 日志策略
)
public interface CustomHttpClient {
    // ...
}
```

## 五、最佳实践

### 5.1 模块职责划分

```
├── framework/
│   └── framework-retrofit/              # 基础框架（无业务逻辑）
│       ├── config/                      # 自动配置
│       └── interceptor/                 # 基础拦截器
├── components/
│   └── component-retrofit/              # 业务组件
│       ├── adapter/                     # 响应码适配器
│       ├── component/                   # BaseUrl 组件
│       └── config/                      # BaseUrl 配置
└── application/
    └── application-community/           # 应用模块
        ├── client/                      # HTTP 客户端定义
        ├── interceptor/                 # 业务拦截器（可选）
        └── service/                     # 业务服务
```

### 5.2 异常处理

统一处理 HTTP 调用异常：

```java
@Service
@Slf4j
public class UserService {

    @Resource
    private ExampleHttpClient exampleHttpClient;

    public UserResponse getUser(Long id) {
        try {
            return exampleHttpClient.getUser(id);
        } catch (IOException e) {
            // 网络异常
            log.error("网络请求失败: {}", e.getMessage(), e);
            throw new RuntimeException("网络请求失败");
        } catch (Exception e) {
            // 其他异常
            log.error("获取用户信息失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取用户信息失败");
        }
    }
}
```

### 5.3 日志管理

- **开发环境**：使用 `log-strategy: body`，查看完整请求和响应
- **生产环境**：使用 `log-strategy: basic` 或 `headers`，减少日志量
- **敏感信息**：通过 `exclude-headers` 排除敏感字段

```yaml
retrofit:
  global-log:
    enable: true
    log-level: info
    log-strategy: headers
    exclude-headers:
      - Authorization
      - X-Token
      - password
```

### 5.4 超时配置建议

根据接口特性合理配置超时时间：

- **查询接口**：10-30 秒
- **创建/更新接口**：30-60 秒
- **批量操作接口**：60-120 秒
- **文件上传接口**：120-300 秒

## 六、常见问题

### Q1: 如何配置多个 BaseUrl？

在配置文件中添加多个服务配置：

```yaml
retrofit:
  baseurl:
    service_a:
      prod: https://api-a.example.com
      test: https://test-api-a.example.com
    service_b:
      prod: https://api-b.example.com
      test: https://test-api-b.example.com
```

### Q2: 如何禁用某个接口的日志？

使用 `@Intercept` 注解的 `exclude` 参数：

```java
@RetrofitClient(baseUrl = "${api.url}")
@Intercept(handler = LoggingInterceptor.class, exclude = "/api/sensitive/**")
public interface MyHttpClient {
    // /api/sensitive/** 路径下的接口不打印日志
}
```

### Q3: 如何处理第三方接口缺少 Content-Type？

使用 `ContentTypeInterceptor` 拦截器：

```java
@RetrofitClient(baseUrl = "${api.url}")
@Intercept(handler = ContentTypeInterceptor.class)
public interface MyHttpClient {
    // 自动为响应添加 Content-Type: application/json
}
```

### Q4: 如何启用异步调用？

将返回类型改为 `Call<T>`：

```java
@GET("/api/user/{id}")
Call<UserResponse> getUserAsync(@Path("id") Long id);
```

使用时：

```java
Call<UserResponse> call = myHttpClient.getUserAsync(1L);
call.enqueue(new Callback<UserResponse>() {
    @Override
    public void onResponse(Call<UserResponse> call, retrofit2.Response<UserResponse> response) {
        // 处理响应
    }

    @Override
    public void onFailure(Call<UserResponse> call, Throwable t) {
        // 处理失败
    }
});
```

## 七、附录

### 7.1 常用注解

| 注解 | 说明 |
|-----|------|
| `@GET` | HTTP GET 请求 |
| `@POST` | HTTP POST 请求 |
| `@PUT` | HTTP PUT 请求 |
| `@DELETE` | HTTP DELETE 请求 |
| `@PATCH` | HTTP PATCH 请求 |
| `@HEAD` | HTTP HEAD 请求 |
| `@OPTIONS` | HTTP OPTIONS 请求 |
| `@Query` | URL 查询参数 |
| `@Path` | URL 路径参数 |
| `@Body` | 请求体（自动序列化为 JSON） |
| `@Field` | Form 表单字段 |
| `@FormUrlEncoded` | 标记 Form 表单请求 |
| `@Header` | 请求头 |
| `@Headers` | 静态请求头 |
| `@Multipart` | 标记 Multipart 请求 |

### 7.2 参考链接

- [Retrofit 官方文档](https://square.github.io/retrofit/)
- [retrofit-spring-boot-starter](https://github.com/LianjiaTech/retrofit-spring-boot-starter)
- [OkHttp 官方文档](https://square.github.io/okhttp/)

---

**文档版本**: v1.0  
**更新日期**: 2025-12-17  
**维护者**: SZU Alumni Team

