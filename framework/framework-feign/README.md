# framework-feign

Feign远程调用框架 - 提供Feign配置和拦截器

## 功能特性

### 1. 全局配置
- ✅ 统一的超时配置（连接超时5秒，读取超时10秒）
- ✅ 日志级别配置（支持NONE、BASIC、HEADERS、FULL）
- ✅ 重试策略配置（默认不重试，可自定义）
- ✅ OkHttp客户端（性能优化）
- ✅ 请求/响应压缩

### 2. 请求拦截器
- ✅ 自动传递认证信息（Authorization、X-User-Id等）
- ✅ 自动传递链路追踪信息（X-Trace-Id等）
- ✅ 自动传递所有X-开头的自定义请求头

### 3. 错误处理
- ✅ 统一的错误解码器
- ✅ HTTP状态码到业务异常的转换
- ✅ 支持Result统一响应格式解析

## 依赖配置

### 在父pom.xml中（已配置）

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-feign</artifactId>
    <version>${project.version}</version>
</dependency>
```

### 在需要使用Feign的模块中

```xml
<dependencies>
    <!-- 引入Feign框架 -->
    <dependency>
        <groupId>com.szu.alumni</groupId>
        <artifactId>framework-feign</artifactId>
    </dependency>
    
    <!-- Spring Cloud OpenFeign -->
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-openfeign</artifactId>
    </dependency>
</dependencies>
```

## 使用方式

### 1. 启用Feign客户端扫描

在启动类上添加`@EnableFeignClients`注解：

```java
@SpringBootApplication
@EnableFeignClients(basePackages = "com.szu.alumni.component.feign.client")
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

### 2. 定义Feign客户端

```java
@FeignClient(
    name = "alumni-auth",              // 服务名称
    path = "/auth/api",                // 接口路径前缀
    contextId = "authClient"           // 上下文ID（可选）
)
public interface AuthClient {
    
    @PostMapping("/verify")
    Result<Boolean> verify(@RequestBody VerifyRequest request);
    
    @GetMapping("/user/{id}")
    Result<UserEntity> getUserById(@PathVariable("id") Long id);
}
```

### 3. 使用Feign客户端

```java
@Service
@RequiredArgsConstructor
public class MyService {
    
    private final AuthClient authClient;
    
    public void doSomething() {
        // 直接调用远程服务
        Result<Boolean> result = authClient.verify(request);
        if (result.getData()) {
            // 验证成功
        }
    }
}
```

## 配置说明

### application.yml配置

```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 5000      # 连接超时（毫秒）
        readTimeout: 10000        # 读取超时（毫秒）
        loggerLevel: FULL         # 日志级别
  
  okhttp:
    enabled: true                 # 启用OkHttp客户端
  
  compression:
    request:
      enabled: true               # 启用请求压缩
    response:
      enabled: true               # 启用响应压缩

# 开启Feign日志（开发环境）
logging:
  level:
    com.szu.alumni.component.feign: DEBUG
    feign: DEBUG
```

## 高级特性

### 1. 自定义Feign配置

如果需要为特定的FeignClient自定义配置，可以创建配置类：

```java
@Configuration
public class CustomFeignConfig {
    
    @Bean
    public Request.Options customOptions() {
        return new Request.Options(
            3, TimeUnit.SECONDS,  // 连接超时
            15, TimeUnit.SECONDS  // 读取超时
        );
    }
}
```

然后在FeignClient上指定配置：

```java
@FeignClient(
    name = "alumni-auth",
    configuration = CustomFeignConfig.class
)
public interface AuthClient {
    // ...
}
```

### 2. 请求头传递

框架会自动传递以下请求头：
- `Authorization` - Token认证
- `X-User-Id` - 用户ID
- `X-Username` - 用户名
- `X-College-Leader-Id` - 学院负责人ID
- `X-Device-Id` - 设备ID
- `X-Trace-Id` - 链路追踪ID
- 所有以`X-`开头的自定义请求头

### 3. 错误处理

当Feign调用失败时，会自动转换为`BaseException`：

```java
try {
    Result<Boolean> result = authClient.verify(request);
} catch (BaseException e) {
    // 处理业务异常
    log.error("远程调用失败: code={}, message={}", e.getCode(), e.getMessage());
}
```

## 注意事项

1. **服务名称**：`@FeignClient(name = "...")`中的name必须与Nacos中注册的服务名一致
2. **上下文ID**：如果多个FeignClient指向同一服务，需要设置不同的`contextId`
3. **超时配置**：根据实际业务调整超时时间，避免雪崩
4. **日志级别**：生产环境建议使用BASIC或NONE级别
5. **重试策略**：根据接口幂等性决定是否开启重试

## 常见问题

### Q1: Feign调用超时怎么办？
A: 检查以下配置：
- `connectTimeout` - 连接超时时间
- `readTimeout` - 读取超时时间
- 检查目标服务是否正常运行
- 检查网络是否畅通

### Q2: 如何传递自定义请求头？
A: 框架会自动传递所有以`X-`开头的请求头，如果需要传递其他请求头，可以修改`FeignRequestInterceptor`中的`HEADER_NAMES`列表。

### Q3: 如何处理Feign调用异常？
A: 使用try-catch捕获`BaseException`，根据错误码和错误信息进行处理。

## 相关文档

- [Spring Cloud OpenFeign官方文档](https://docs.spring.io/spring-cloud-openfeign/docs/current/reference/html/)
- [Feign官方文档](https://github.com/OpenFeign/feign)

