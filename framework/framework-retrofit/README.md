# Framework Retrofit

## 模块说明

本模块提供 Retrofit HTTP 客户端的基础框架支持，包括自动配置、拦截器等基础设施。

## 功能特性

### 1. 自动配置
- 基于 Spring Boot 自动装配机制
- 无需手动配置，引入依赖即可使用
- 支持自定义配置覆盖

### 2. 拦截器支持
- **JsonLoggingInterceptor**: JSON 格式日志拦截器
- **DynamicBaseUrlInterceptor**: 动态 BaseUrl 切换拦截器
- **ContentTypeInterceptor**: Content-Type 修复拦截器

### 3. 日志功能
- 请求/响应详细日志
- JSON 格式输出，便于日志采集
- 支持日志大小限制

## 快速开始

### 1. 添加依赖

在业务模块的 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-retrofit</artifactId>
</dependency>
```

### 2. 配置文件

在 `application.yml` 或 Nacos 配置中心添加：

```yaml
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

  # 全局超时配置
  global-timeout:
    read-timeout-ms: 60000
    write-timeout-ms: 60000
    connect-timeout-ms: 60000
```

### 3. 定义 HTTP 客户端

```java
package com.szu.alumni.component.xxx.client;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import retrofit2.http.*;

@RetrofitClient(baseUrl = "${api.base.url}")
public interface MyHttpClient {
    
    @GET("/api/user/{id}")
    User getUser(@Path("id") Long id);
    
    @POST("/api/user")
    User createUser(@Body User user);
}
```

## 拦截器使用

### 动态 BaseUrl 拦截器

```java
@RetrofitClient(baseUrl = "${default.url}")
@Intercept(handler = DynamicBaseUrlInterceptor.class)
public interface MyHttpClient {
    
    @GET("/api/user")
    User getUser(@Header("X-Dynamic-BaseUrl") String baseUrl);
}
```

### Content-Type 修复拦截器

```java
@RetrofitClient(baseUrl = "${api.url}")
@Intercept(handler = ContentTypeInterceptor.class)
public interface MyHttpClient {
    // 自动修复缺少 Content-Type 的响应
}
```

## 注意事项

1. 本模块只提供基础框架支持，不包含任何业务逻辑
2. 业务相关的 HTTP 客户端应该定义在 `component-xxx` 模块中
3. 日志默认以 INFO 级别输出，生产环境可调整为 WARN
4. 大响应体会被自动截断，防止内存溢出

## 依赖说明

核心依赖：
- `retrofit-spring-boot-starter`: Retrofit Spring Boot 集成
- `jackson-databind`: JSON 序列化/反序列化
- `okhttp`: HTTP 客户端

## 更新日志

### v1.0.0 (2025-12-17)
- 初始版本
- 支持自动配置
- 提供基础拦截器
- JSON 格式日志输出

