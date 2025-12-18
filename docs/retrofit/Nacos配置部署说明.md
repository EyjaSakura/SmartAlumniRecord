# Retrofit Nacos 配置部署说明

## 一、Nacos 配置文件创建

### 1.1 登录 Nacos 控制台

访问：`http://49.235.189.33:8848/nacos`

### 1.2 创建 Retrofit 全局配置

**配置信息：**
- **Data ID**: `retrofit-config.yaml`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `YAML`
- **配置内容**: 见下方完整配置

**完整配置内容：**

```yaml
# ====================================
# Retrofit 全局配置
# ====================================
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
  # 全局日志配置
  # ====================================
  global-log:
    # 启用日志打印
    enable: true
    # 日志级别：trace < debug < info < warn < error
    # 开发环境建议: debug 或 info
    # 生产环境建议: warn 或 error
    log-level: info
    # 日志策略：
    # - none: 不打印任何日志
    # - basic: 打印请求行和响应行
    # - headers: 打印请求行、响应行、请求头、响应头
    # - body: 打印完整的请求和响应内容（包括请求体和响应体）
    log-strategy: body
    # 聚合控制台日志输出（将请求和响应信息分别聚合成一条日志）
    aggregate-console-log: true
    # 禁用空响应日志（避免无用的日志输出）
    disable-void-log: true
    # 排除敏感字段（防止敏感信息泄露）
    exclude-headers:
      - Authorization
      - X-Token
      - token
      - password
      - secret
      - key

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
      - response_status_not_2xx  # 响应状态码非 2xx 时重试
      - occur_io_exception        # 发生 IO 异常时重试

  # ====================================
  # 全局超时配置
  # ====================================
  global-timeout:
    # 读取超时（毫秒）
    # 建议：普通接口 30-60秒，长时间任务 120秒以上
    read-timeout-ms: 60000
    # 写入超时（毫秒）
    # 建议：普通接口 30-60秒，文件上传 120秒以上
    write-timeout-ms: 60000
    # 连接超时（毫秒）
    # 建议：5-10秒
    connect-timeout-ms: 10000
    # 调用超时（毫秒，0 表示无限制）
    call-timeout-ms: 0

# ====================================
# BaseUrl 配置（支持多服务、多环境）
# ====================================
baseurl:
  # =====================================
  # 第三方服务配置
  # =====================================
  # 腾讯地图服务
  tencent:
    map: https://apis.map.qq.com
  
  # 微信服务
  wechat:
    api: https://api.weixin.qq.com

# ====================================
# 腾讯地图 API 配置
# ====================================
map:
  tencent:
    # 腾讯地图 API Key（请替换为你的 Key）
    key: YOUR_TENCENT_MAP_API_KEY
```

## 二、应用模块配置

### 2.1 添加依赖（pom.xml）

在需要使用 Retrofit 的应用模块中添加依赖：

```xml
<!-- component-retrofit (包含 framework-retrofit，用于调用第三方HTTP接口) -->
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-retrofit</artifactId>
</dependency>
```

**说明：** 版本由根 `pom.xml` 统一管理，无需在此处指定版本号。

### 2.2 配置 Nacos 引用（application.yml）

在应用模块的 `application.yml` 中添加 Nacos 共享配置：

```yaml
spring:
  cloud:
    nacos:
      config:
        # 共享配置
        shared-configs:
          # Retrofit 全局配置
          - data-id: retrofit-config.yaml
            group: DEFAULT_GROUP
            refresh: true  # 支持动态刷新
```

**完整示例（application-community）：**

```yaml
server:
  port: 9002

spring:
  application:
    name: alumni-community
  cloud:
    nacos:
      username: nacos
      password: a8Xk2mN9pL
      discovery:
        server-addr: 49.235.189.33:8848
      config:
        server-addr: 49.235.189.33:8848
        # 共享配置
        shared-configs:
          # Retrofit 全局配置
          - data-id: retrofit-config.yaml
            group: DEFAULT_GROUP
            refresh: true
          # 社区服务地区配置
          - data-id: alumni-community-location.yaml
            group: DEFAULT_GROUP
            refresh: true
  config:
    import:
      - nacos:application.yml
      - nacos:${spring.application.name}.yml
```

## 三、配置说明

### 3.1 全局配置优先级

1. **全局配置**（retrofit-config.yaml）：适用于所有 HTTP 客户端
2. **客户端配置**（@RetrofitClient 注解）：可覆盖全局配置
3. **方法配置**（HTTP 方法注解）：优先级最高

### 3.2 超时配置说明

**全局配置（推荐）：**

在 `retrofit-config.yaml` 中配置：

```yaml
retrofit:
  global-timeout:
    connect-timeout-ms: 10000  # 连接超时：10秒
    read-timeout-ms: 60000     # 读取超时：60秒
    write-timeout-ms: 60000    # 写入超时：60秒
```

**客户端单独配置（不推荐）：**

```java
@RetrofitClient(
    baseUrl = "https://api.example.com",
    connectTimeoutMs = 10000,  // 会覆盖全局配置
    readTimeoutMs = 30000,
    writeTimeoutMs = 30000
)
public interface MyHttpClient { }
```

**最佳实践：**
- ✅ 使用全局配置，统一管理超时时间
- ✅ 只在特殊场景下单独配置（如文件上传接口需要更长超时）
- ❌ 避免在每个客户端都重复配置

### 3.3 BaseUrl 配置说明

**配置格式：**

```yaml
baseurl:
  服务提供商:
    服务名称: URL
```

**示例：**

```yaml
baseurl:
  tencent:
    map: https://apis.map.qq.com
  wechat:
    api: https://api.weixin.qq.com
```

**使用方式：**

```java
@RetrofitClient(baseUrl = "${baseurl.tencent.map}")
public interface TencentMapHttpClient { }
```

### 3.4 API Key 配置

**腾讯地图 API Key：**

```yaml
map:
  tencent:
    key: YOUR_TENCENT_MAP_API_KEY
```

**使用方式：**

```java
@Value("${map.tencent.key}")
private String apiKey;
```

## 四、配置验证

### 4.1 检查配置是否生效

启动应用后，查看日志：

```
=== Retrofit 框架初始化 ===
注册 Retrofit 自定义日志拦截器: JsonLoggingInterceptor
=== Retrofit 业务组件初始化 ===
已扫描包：adapter, config, client, http
```

### 4.2 测试 HTTP 调用

```java
@RestController
@RequestMapping("/test")
public class TestController {
    
    @Resource
    private TencentMapClient tencentMapClient;
    
    @GetMapping("/districts")
    public List<DistrictInfo> getDistricts() {
        return tencentMapClient.getDistrictList();
    }
}
```

访问：`http://localhost:9002/test/districts`

查看日志输出的 HTTP 请求和响应信息。

## 五、常见问题

### Q1: 配置不生效？

**检查步骤：**
1. 确认 Nacos 中已创建 `retrofit-config.yaml`
2. 确认 `application.yml` 中已添加共享配置
3. 确认 Nacos 服务地址正确
4. 查看应用启动日志是否有加载配置的提示

### Q2: 超时时间如何调整？

**方式1：在 Nacos 中修改全局配置（推荐）**

修改 `retrofit-config.yaml` 中的 `global-timeout` 配置，保存后会自动刷新。

**方式2：针对特定客户端单独配置**

```java
@RetrofitClient(
    baseUrl = "${baseurl.xxx}",
    readTimeoutMs = 120000  // 只针对这个客户端设置2分钟超时
)
```

### Q3: 如何添加新的第三方服务？

**步骤：**

1. 在 Nacos 的 `retrofit-config.yaml` 中添加 BaseUrl：
   ```yaml
   baseurl:
     新服务提供商:
       服务名: URL
   ```

2. 创建 HTTP 客户端接口：
   ```java
   @RetrofitClient(baseUrl = "${baseurl.新服务提供商.服务名}")
   public interface NewServiceHttpClient { }
   ```

3. 创建业务客户端封装：
   ```java
   @Component
   public class NewServiceClient {
       @Resource
       private NewServiceHttpClient httpClient;
   }
   ```

### Q4: 日志太多怎么办？

**方式1：调整日志级别**

在 Nacos 中修改：

```yaml
retrofit:
  global-log:
    log-level: warn  # 只输出警告和错误
    log-strategy: basic  # 只输出基本信息
```

**方式2：排除敏感字段**

```yaml
retrofit:
  global-log:
    exclude-headers:
      - Authorization
      - token
      - password
```

## 六、环境配置建议

### 开发环境

```yaml
retrofit:
  global-log:
    enable: true
    log-level: debug
    log-strategy: body  # 查看完整请求响应
  global-timeout:
    connect-timeout-ms: 10000
    read-timeout-ms: 60000
```

### 测试环境

```yaml
retrofit:
  global-log:
    enable: true
    log-level: info
    log-strategy: headers  # 只看请求头和响应头
  global-timeout:
    connect-timeout-ms: 10000
    read-timeout-ms: 60000
```

### 生产环境

```yaml
retrofit:
  global-log:
    enable: true
    log-level: warn  # 只记录警告和错误
    log-strategy: basic  # 只记录基本信息
  global-timeout:
    connect-timeout-ms: 5000
    read-timeout-ms: 30000
  global-retry:
    enable: true
    max-retries: 3  # 生产环境增加重试次数
```

## 七、部署清单

### 7.1 Nacos 配置清单

- [x] 创建 `retrofit-config.yaml` 配置文件
- [x] 配置 BaseUrl（`baseurl.tencent.map`）
- [x] 配置腾讯地图 API Key（`map.tencent.key`）
- [x] 配置全局超时时间
- [x] 配置全局日志级别

### 7.2 应用模块清单

- [x] `pom.xml` 添加 `component-retrofit` 依赖
- [x] `application.yml` 引入 Nacos 共享配置
- [x] HTTP 客户端使用全局配置（移除单独超时配置）
- [x] 测试 HTTP 调用是否正常

## 八、参考文档

- [Retrofit 集成使用指南](./Retrofit集成使用指南.md)
- [腾讯地图 API 使用说明](./腾讯地图API使用说明.md)
- [Nacos 官方文档](https://nacos.io/docs/)

---

**文档版本**: v1.0  
**更新日期**: 2025-12-17  
**维护者**: SZU Alumni Team

