# Retrofit Nacos 配置说明

## 一、Nacos 配置文件创建

### 1.1 登录 Nacos 控制台

访问 Nacos 控制台地址（例如：`http://localhost:8848/nacos`）

### 1.2 创建配置文件

1. 进入 **配置管理** > **配置列表**
2. 点击 **+** 创建配置
3. 填写以下信息：

| 配置项 | 值 | 说明 |
|-------|-----|-----|
| Data ID | `retrofit-config.yaml` | 配置文件标识 |
| Group | `DEFAULT_GROUP` | 配置分组 |
| 配置格式 | `YAML` | 配置文件格式 |
| 配置内容 | 见下方 | 复制 nacos-config-retrofit.yaml 内容 |

### 1.3 配置内容

复制 `docs/retrofit/nacos-config-retrofit.yaml` 文件的内容到配置内容框中。

核心配置项：

```yaml
retrofit:
  # 全局配置
  global-log:
    enable: true
    log-level: info
    log-strategy: body
  
  # BaseUrl 配置
  baseurl:
    # 示例服务
    user_service:
      prod: https://user-api.example.com
      test: https://test-user-api.example.com
      dev: http://localhost:9001
```

## 二、应用配置

### 2.1 bootstrap.yml 配置

在应用模块的 `src/main/resources/bootstrap.yml` 中添加：

```yaml
spring:
  application:
    name: application-community  # 应用名称
  profiles:
    active: dev  # 当前环境
  cloud:
    nacos:
      # Nacos 服务地址
      server-addr: localhost:8848
      # 配置中心
      config:
        server-addr: ${spring.cloud.nacos.server-addr}
        namespace: ${NACOS_NAMESPACE:}  # 命名空间（可选）
        group: DEFAULT_GROUP
        file-extension: yaml
        # 共享配置
        shared-configs:
          - data-id: retrofit-config.yaml
            group: DEFAULT_GROUP
            refresh: true  # 支持动态刷新
```

### 2.2 pom.xml 依赖

确保已添加 Nacos 配置依赖：

```xml
<dependencies>
    <!-- Nacos Config -->
    <dependency>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
    </dependency>
    
    <!-- Retrofit 组件 -->
    <dependency>
        <groupId>com.szu.alumni</groupId>
        <artifactId>component-retrofit</artifactId>
    </dependency>
</dependencies>
```

## 三、配置项说明

### 3.1 全局日志配置

```yaml
retrofit:
  global-log:
    enable: true              # 是否启用日志
    log-level: info           # 日志级别（trace/debug/info/warn/error）
    log-strategy: body        # 日志策略（none/basic/headers/body）
    aggregate-console-log: true   # 聚合日志输出
    disable-void-log: true    # 禁用空响应日志
    exclude-headers:          # 排除敏感字段
      - Authorization
      - token
      - password
```

**日志策略说明：**
- `none`: 不打印任何日志
- `basic`: 打印请求行和响应行（推荐生产环境）
- `headers`: 打印请求/响应行和头信息
- `body`: 打印完整的请求和响应内容（推荐开发环境）

### 3.2 全局重试配置

```yaml
retrofit:
  global-retry:
    enable: true              # 是否启用重试
    interval-ms: 1000         # 重试间隔（毫秒）
    max-retries: 2            # 最大重试次数
    retry-rules:              # 重试规则
      - response_status_not_2xx   # 响应状态码非 2xx 时重试
      - occur_io_exception        # 发生 IO 异常时重试
```

### 3.3 全局超时配置

```yaml
retrofit:
  global-timeout:
    connect-timeout-ms: 10000    # 连接超时（毫秒）
    read-timeout-ms: 60000       # 读取超时（毫秒）
    write-timeout-ms: 60000      # 写入超时（毫秒）
    call-timeout-ms: 0           # 调用超时（0 表示无限制）
```

**超时配置建议：**
- **查询接口**: 10-30 秒
- **创建/更新接口**: 30-60 秒
- **批量操作**: 60-120 秒
- **文件上传**: 120-300 秒

### 3.4 BaseUrl 配置

```yaml
retrofit:
  baseurl:
    # 格式：服务标识（小写下划线）
    service_name:
      环境编码: URL
    
    # 示例
    user_service:
      prod: https://user-api.example.com
      test: https://test-user-api.example.com
      dev: http://localhost:9001
```

**命名规范：**
- 服务标识：小写字母 + 下划线（如 `user_service`）
- 环境编码：prod（生产）、test（测试）、dev（开发）
- 使用时会自动转换为大写：`USER_SERVICE_PROD`

## 四、使用示例

### 4.1 基本使用

```java
package com.szu.alumni.application.community.service;

import com.szu.alumni.component.retrofit.component.BaseUrlComponent;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Resource
    private BaseUrlComponent baseUrlComponent;

    public void example() {
        // 方式1：使用服务编码获取
        String url1 = baseUrlComponent.getBaseUrl("USER_SERVICE_PROD");
        System.out.println(url1);  // https://user-api.example.com
        
        // 方式2：使用服务和环境获取
        String url2 = baseUrlComponent.getBaseUrl("user_service", "prod");
        System.out.println(url2);  // https://user-api.example.com
        
        // 方式3：获取或使用默认值
        String url3 = baseUrlComponent.getBaseUrlOrDefault(
            "UNKNOWN_SERVICE", 
            "https://default.com"
        );
        
        // 方式4：检查是否存在
        boolean exists = baseUrlComponent.exists("USER_SERVICE_PROD");
    }
}
```

### 4.2 与 HTTP 客户端结合使用

```java
package com.szu.alumni.application.community.client;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.github.lianjiatech.retrofit.spring.boot.interceptor.Intercept;
import com.szu.alumni.framework.retrofit.interceptor.DynamicBaseUrlInterceptor;
import retrofit2.http.*;

import static com.szu.alumni.component.retrofit.constants.RetrofitConstants.DYNAMIC_BASE_URL_HEADER;

/**
 * 用户服务客户端
 */
@RetrofitClient(baseUrl = "${retrofit.baseurl.user_service.prod}")
@Intercept(handler = DynamicBaseUrlInterceptor.class)
public interface UserHttpClient {
    
    @GET("/api/user/{id}")
    UserResponse getUser(
            @Path("id") Long id,
            @Header(DYNAMIC_BASE_URL_HEADER) String baseUrl);
}
```

在 Service 中使用：

```java
@Service
public class UserBusinessService {

    @Resource
    private UserHttpClient userHttpClient;
    
    @Resource
    private BaseUrlComponent baseUrlComponent;

    public UserResponse getUser(Long id, String env) {
        // 根据环境动态获取 BaseUrl
        String baseUrl = baseUrlComponent.getBaseUrl("user_service", env);
        return userHttpClient.getUser(id, baseUrl);
    }
}
```

## 五、环境配置

### 5.1 多环境配置

在 Nacos 配置文件中使用 Spring Profile 区分环境：

```yaml
---
# 开发环境
spring:
  config:
    activate:
      on-profile: dev

retrofit:
  global-log:
    log-level: debug
    log-strategy: body

---
# 生产环境
spring:
  config:
    activate:
      on-profile: prod

retrofit:
  global-log:
    log-level: warn
    log-strategy: basic
```

### 5.2 启动应用时指定环境

```bash
# 开发环境
java -jar app.jar --spring.profiles.active=dev

# 测试环境
java -jar app.jar --spring.profiles.active=test

# 生产环境
java -jar app.jar --spring.profiles.active=prod
```

## 六、动态刷新

### 6.1 启用动态刷新

在 `bootstrap.yml` 中设置 `refresh: true`：

```yaml
spring:
  cloud:
    nacos:
      config:
        shared-configs:
          - data-id: retrofit-config.yaml
            group: DEFAULT_GROUP
            refresh: true  # 启用动态刷新
```

### 6.2 触发刷新

1. 在 Nacos 控制台修改配置
2. 点击 **发布** 按钮
3. 应用会自动刷新配置（无需重启）

### 6.3 验证刷新

查看应用日志，会输出类似信息：

```
[Nacos Config] dataId=retrofit-config.yaml, group=DEFAULT_GROUP
BaseUrlProperties 初始化完成，共加载 10 个服务配置
```

## 七、最佳实践

### 7.1 配置组织

**按功能分组：**

```yaml
retrofit:
  baseurl:
    # 第三方服务
    wechat:
      prod: https://api.weixin.qq.com
    sms_service:
      prod: https://sms.example.com
    
    # 内部服务
    user_service:
      prod: https://user-api.example.com
    order_service:
      prod: https://order-api.example.com
```

### 7.2 命名规范

- **服务标识**: 小写字母 + 下划线（如 `user_service`）
- **环境编码**: prod / test / dev
- **避免使用**: 特殊字符、中文、空格

### 7.3 安全配置

**排除敏感字段：**

```yaml
retrofit:
  global-log:
    exclude-headers:
      - Authorization
      - X-Token
      - token
      - password
      - secret
      - app-secret
```

### 7.4 生产环境优化

```yaml
# 生产环境配置
retrofit:
  global-log:
    enable: true
    log-level: warn        # 只记录警告和错误
    log-strategy: basic    # 只打印基本信息
  global-retry:
    enable: true
    max-retries: 3         # 增加重试次数
  global-timeout:
    connect-timeout-ms: 5000
    read-timeout-ms: 30000
```

## 八、故障排查

### 8.1 配置未生效

**检查清单：**
1. Nacos 服务是否正常运行
2. `bootstrap.yml` 中 Nacos 地址是否正确
3. Data ID 和 Group 是否匹配
4. 配置格式是否正确（YAML 缩进）
5. 应用是否成功连接到 Nacos

**查看日志：**

```bash
# 查看 Nacos 连接日志
grep "Nacos Config" application.log

# 查看配置加载日志
grep "BaseUrlProperties" application.log
```

### 8.2 动态刷新失败

**可能原因：**
1. `refresh: true` 未设置
2. Nacos 版本不兼容
3. 网络问题导致刷新通知丢失

**解决方案：**
1. 检查配置文件
2. 重启应用
3. 检查网络连接

### 8.3 BaseUrl 获取失败

**错误信息：**
```
IllegalArgumentException: 未找到服务编码对应的 BaseUrl: USER_SERVICE_PROD
```

**解决方案：**
1. 检查 Nacos 配置中是否存在对应的 BaseUrl
2. 检查服务标识和环境编码是否正确
3. 检查配置是否已刷新到应用

## 九、参考文档

- [Nacos 官方文档](https://nacos.io/docs/)
- [Spring Cloud Alibaba Nacos Config](https://github.com/alibaba/spring-cloud-alibaba/wiki/Nacos-config)
- [Retrofit 官方文档](https://square.github.io/retrofit/)
- [项目 Retrofit 集成使用指南](./Retrofit集成使用指南.md)

---

**文档版本**: v1.0  
**更新日期**: 2025-12-17  
**维护者**: SZU Alumni Team

