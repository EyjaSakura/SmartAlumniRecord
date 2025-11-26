# component-feign

Feign业务组件 - 提供业务系统的远程调用客户端

## 功能说明

本模块提供了项目内部各服务之间的Feign远程调用客户端，所有的服务间调用都应该通过这里的Client进行。

## 模块结构

```
component-feign/
├── src/main/java/com/szu/alumni/component/feign/
│   └── client/                          # Feign客户端接口
│       ├── AuthTokenClient.java         # 认证Token客户端
│       └── UserClient.java              # 用户服务客户端
└── README.md
```

## 已有客户端

### 1. AuthTokenClient - 认证Token客户端

用于调用auth服务的内部Token验证接口。

**接口列表：**
- `checkToken(String token)` - 检查Token是否有效（包含验证、续期、更新访问时间）

**使用示例：**

```java
@Service
@RequiredArgsConstructor
public class GatewayService {
    
    private final AuthTokenClient authTokenClient;
    
    public boolean validateToken(String token) {
        Result<Boolean> result = authTokenClient.checkToken(token);
        return result.getData();
    }
}
```

### 2. UserClient - 用户服务客户端

用于调用auth服务的用户相关接口。

**接口列表：**
- `getUserById(Long userId)` - 根据用户ID获取用户信息

**使用示例：**

```java
@Service
@RequiredArgsConstructor
public class ProfileService {
    
    private final UserClient userClient;
    
    public UserEntity getUserInfo(Long userId) {
        Result<UserEntity> result = userClient.getUserById(userId);
        return result.getData();
    }
}
```

## 如何使用

### 步骤1：添加依赖（自动启用）

在需要使用Feign的模块的pom.xml中添加依赖，**无需手动添加@EnableFeignClients注解**：

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-feign</artifactId>
</dependency>
```

**🎉 新特性：自动扫描**
- 引入依赖后，Feign客户端会自动启用
- 自动扫描`com.szu.alumni.component.feign.client`包下的所有Feign客户端
- 无需在启动类上添加`@EnableFeignClients`注解

### 步骤2：直接注入并使用

```java
@Service
@RequiredArgsConstructor
public class MyService {
    
    // 直接注入即可使用，无需任何额外配置
    private final AuthTokenClient authTokenClient;
    private final UserClient userClient;
    
    public void doSomething() {
        // 使用Feign客户端调用远程服务
        Result<Boolean> tokenValid = authTokenClient.checkToken("token");
        Result<UserEntity> user = userClient.getUserById(1L);
    }
}
```

### 完整示例

**1. 添加依赖到pom.xml**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-feign</artifactId>
</dependency>
```

**2. 启动类（无需任何额外注解）**
```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

**3. 使用Feign客户端**
```java
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {
    
    private final AuthTokenClient authTokenClient;
    private final UserClient userClient;
    
    @GetMapping("/validate")
    public Result<Boolean> validateToken(@RequestParam String token) {
        return authTokenClient.checkToken(token);
    }
    
    @GetMapping("/user/{userId}")
    public Result<UserEntity> getUser(@PathVariable Long userId) {
        return userClient.getUserById(userId);
    }
}
```

## 如何添加新的客户端

### 1. 创建Feign客户端接口

在`client`包下创建新的接口，参考以下模板：

```java
package com.szu.alumni.component.feign.client;

import com.szu.alumni.framework.base.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * XXX服务客户端
 * 用于调用XXX服务的接口
 * 
 * @author SmartAlumniRecord
 */
@FeignClient(
    name = "alumni-xxx",           // 服务名称（Nacos注册的名称）
    path = "/xxx/api",             // 接口路径前缀
    contextId = "xxxClient"        // 上下文ID（必须唯一）
)
public interface XxxClient {

    /**
     * 接口描述
     * 
     * @param param 参数说明
     * @return 返回值说明
     */
    @GetMapping("/method")
    Result<String> method(@RequestParam("param") String param);
}
```

### 2. 接口设计规范

#### 2.1 命名规范
- 客户端接口名：`{服务名}Client`，如`AuthTokenClient`、`UserClient`
- contextId：`{服务名首字母小写}Client`，如`authTokenClient`、`userClient`

#### 2.2 路径规范
- name：必须与Nacos中注册的服务名一致
- path：接口路径前缀，一般为`/{模块}/{功能}`
- 方法路径：具体的接口路径

#### 2.3 参数规范
- 使用`@RequestParam`传递查询参数
- 使用`@PathVariable`传递路径参数
- 使用`@RequestBody`传递请求体
- 所有参数必须添加注解，包括参数名

#### 2.4 返回值规范
- 统一使用`Result<T>`封装返回值
- 泛型T为具体的业务对象类型

### 3. 完整示例

```java
@FeignClient(
    name = "alumni-community",
    path = "/community/post",
    contextId = "postClient"
)
public interface PostClient {

    /**
     * 发布帖子
     * 
     * @param request 发布请求
     * @return 帖子ID
     */
    @PostMapping
    Result<Long> publishPost(@RequestBody PublishPostRequest request);
    
    /**
     * 获取帖子详情
     * 
     * @param postId 帖子ID
     * @return 帖子详情
     */
    @GetMapping("/{postId}")
    Result<PostEntity> getPostById(@PathVariable("postId") Long postId);
    
    /**
     * 删除帖子
     * 
     * @param postId 帖子ID
     * @return 是否成功
     */
    @DeleteMapping("/{postId}")
    Result<Boolean> deletePost(@PathVariable("postId") Long postId);
}
```

## 服务列表

当前项目中的服务：

| 服务名 | Nacos注册名 | 端口 | 说明 |
|-------|-----------|------|------|
| 网关服务 | alumni-gateway | 9000 | API网关 |
| 认证服务 | alumni-auth | 9001 | 认证授权 |
| 社区服务 | alumni-community | 9002 | 社区功能 |
| AI服务 | alumni-agent | 9003 | AI智能体 |
| 管理服务 | alumni-manager | 9004 | 系统管理 |

## 自动扫描原理

本模块使用Spring Boot 3的自动配置机制实现Feign客户端自动扫描：

1. **自动配置类**：`ComponentFeignAutoConfiguration`
   - 使用`@EnableFeignClients`注解自动启用Feign
   - 自动扫描`com.szu.alumni.component.feign.client`包
   
2. **自动配置注册**：通过`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
   - Spring Boot 3会自动加载此配置类
   - 无需在启动类上添加任何注解

3. **使用要求**：
   - 所有Feign客户端必须放在`com.szu.alumni.component.feign.client`包下
   - 引入`component-feign`依赖后自动生效

## 注意事项

1. **自动扫描**：✅ 无需手动添加`@EnableFeignClients`注解，引入依赖即可自动启用
2. **服务发现**：确保目标服务已在Nacos中注册
3. **权限控制**：远程调用会自动传递认证信息，目标服务会进行权限校验
4. **超时配置**：默认连接超时5秒，读取超时10秒
5. **错误处理**：捕获`BaseException`处理远程调用异常
6. **内部接口**：对于不需要权限校验的内部接口，路径应包含`/internal/`
7. **客户端位置**：所有Feign客户端必须在`com.szu.alumni.component.feign.client`包下才能被扫描到

## 常见问题

### Q1: 如何调用内部接口（不需要权限）？
A: 内部接口路径应包含`/internal/`，如`/auth/internal/token/check`

### Q2: 如何传递当前用户信息？
A: 框架会自动传递`X-User-Id`、`X-Username`等请求头，无需手动设置

### Q3: 如何处理远程调用失败？
A: 使用try-catch捕获`BaseException`，根据错误码处理

```java
try {
    Result<Boolean> result = authTokenClient.checkToken(token);
    return result.getData();
} catch (BaseException e) {
    log.error("Token验证失败: {}", e.getMessage());
    return false;
}
```

## 相关文档

- [framework-feign文档](../../framework/framework-feign/README.md)
- [Spring Cloud OpenFeign官方文档](https://docs.spring.io/spring-cloud-openfeign/docs/current/reference/html/)

