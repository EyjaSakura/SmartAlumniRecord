# Component Retrofit

## 模块说明

本模块提供 Retrofit 业务组件支持，包括 BaseUrl 配置管理、响应码适配等业务相关功能。

## 功能特性

### 1. BaseUrl 配置管理
- 支持多服务、多环境配置
- 支持配置动态刷新（Nacos）
- 提供统一的 BaseUrl 查询接口

### 2. 响应码适配
- 将第三方响应码转换为系统标准响应码
- 支持多平台响应码映射
- 便于统一异常处理

### 3. 常量定义
- 提供 Retrofit 相关常量
- 统一超时时间配置
- 统一请求头名称定义

## 快速开始

### 1. 添加依赖

在业务模块的 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-retrofit</artifactId>
</dependency>
```

### 2. 配置 BaseUrl

在 `application.yml` 或 Nacos 配置中心添加：

```yaml
retrofit:
  baseurl:
    # 服务 A
    service_a:
      prod: https://api-a.example.com
      test: https://test-api-a.example.com
    # 服务 B
    service_b:
      prod: https://api-b.example.com
      test: https://test-api-b.example.com
```

### 3. 定义 HTTP 客户端

```java
package com.szu.alumni.application.xxx.client;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitScan;
import retrofit2.http.*;

@RetrofitClient(baseUrl = "${retrofit.baseurl.service_a.prod}")
public interface ServiceAClient {
    
    @GET("/api/user/{id}")
    UserResponse getUser(@Path("id") Long id);
    
    @POST("/api/user")
    UserResponse createUser(@Body UserRequest request);
}
```

### 4. 使用客户端

```java
package com.szu.alumni.application.xxx.service;

import com.szu.alumni.application.xxx.client.ServiceAClient;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Resource
    private ServiceAClient serviceAClient;

    public UserResponse getUser(Long id) {
        return serviceAClient.getUser(id);
    }
}
```

### 5. 使用动态 BaseUrl

```java
package com.szu.alumni.application.xxx.client;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.github.lianjiatech.retrofit.spring.boot.interceptor.Intercept;
import com.szu.alumni.framework.retrofit.interceptor.DynamicBaseUrlInterceptor;
import retrofit2.http.*;

import static com.szu.alumni.component.retrofit.constants.RetrofitConstants.DYNAMIC_BASE_URL_HEADER;

@RetrofitClient(baseUrl = "${retrofit.baseurl.service_a.prod}")
@Intercept(handler = DynamicBaseUrlInterceptor.class)
public interface ServiceAClient {
    
    @GET("/api/user/{id}")
    UserResponse getUser(
            @Path("id") Long id,
            @Header(DYNAMIC_BASE_URL_HEADER) String baseUrl);
}
```

在 Service 中使用：

```java
@Service
public class UserService {

    @Resource
    private ServiceAClient serviceAClient;
    
    @Resource
    private BaseUrlComponent baseUrlComponent;

    public UserResponse getUser(Long id, String env) {
        // 根据环境动态获取 BaseUrl
        String baseUrl = baseUrlComponent.getBaseUrl("service_a", env);
        return serviceAClient.getUser(id, baseUrl);
    }
}
```

## 组件说明

### BaseUrlComponent

提供 BaseUrl 查询功能：

```java
@Resource
private BaseUrlComponent baseUrlComponent;

// 方式1：使用服务编码
String url = baseUrlComponent.getBaseUrl("SERVICE_A_PROD");

// 方式2：使用服务和环境
String url = baseUrlComponent.getBaseUrl("service_a", "prod");

// 方式3：获取或使用默认值
String url = baseUrlComponent.getBaseUrlOrDefault("SERVICE_A_PROD", "https://default.com");

// 方式4：检查是否存在
boolean exists = baseUrlComponent.exists("SERVICE_A_PROD");
```

### ResponseCodeAdapter

提供响应码适配功能：

```java
@Resource
private ResponseCodeAdapter responseCodeAdapter;

// 适配响应码
String systemCode = responseCodeAdapter.adapt("PLATFORM_A", "200");

// 检查是否成功
boolean success = responseCodeAdapter.isSuccess("PLATFORM_A", "200");

// 注册新的响应码映射
Map<String, String> mapping = new HashMap<>();
mapping.put("200", "SUCCESS");
mapping.put("500", "ERROR");
responseCodeAdapter.registerMapping("PLATFORM_B", mapping);
```

## 最佳实践

### 1. 模块职责划分

- **framework-retrofit**: 基础框架，不包含业务逻辑
- **component-retrofit**: 业务组件，提供 BaseUrl 管理等功能
- **application-xxx**: 应用模块，定义具体的 HTTP 客户端

### 2. 客户端定义位置

在 `application-xxx` 模块中定义 HTTP 客户端：

```
application/
└── application-xxx/
    └── src/main/java/com/szu/alumni/application/xxx/
        ├── client/           # HTTP 客户端定义
        │   ├── ServiceAClient.java
        │   └── ServiceBClient.java
        └── service/          # 业务服务
            └── UserService.java
```

### 3. 配置管理

建议使用 Nacos 配置中心管理 BaseUrl，便于动态调整：

- 开发环境：指向测试服务
- 生产环境：指向生产服务
- 灰度环境：部分流量指向新版本

### 4. 异常处理

统一处理 HTTP 调用异常：

```java
@Service
public class UserService {

    @Resource
    private ServiceAClient serviceAClient;

    public UserResponse getUser(Long id) {
        try {
            return serviceAClient.getUser(id);
        } catch (Exception e) {
            log.error("调用服务 A 失败: {}", e.getMessage(), e);
            throw new BusinessException("获取用户信息失败");
        }
    }
}
```

## 注意事项

1. BaseUrl 必须以 `/` 结尾
2. 请求路径不要以 `/` 开头
3. 动态 BaseUrl 优先级高于配置文件
4. 响应码映射需要在应用启动时注册
5. 生产环境建议关闭详细日志

## 依赖关系

```
component-retrofit
├── framework-retrofit (基础框架)
├── component-common (通用组件)
└── spring-boot-starter
```

## 更新日志

### v1.0.0 (2025-12-17)
- 初始版本
- 支持 BaseUrl 配置管理
- 支持响应码适配
- 提供常量定义

