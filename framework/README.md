# Framework 模块 - 基础Starter

## 模块说明

Framework模块是纯技术框架层，提供开箱即用的基础技术能力，所有子模块均支持**Spring Boot自动配置**。

## 自动配置特性

所有子模块（除framework-base外）都实现了Spring Boot 3.x的自动配置机制：
- 引入依赖后自动注册相关Bean
- 无需手动扫描包路径
- 无需添加@ComponentScan
- 通过`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`实现

## 子模块列表

### 1. framework-base（基础工具 - 核心Starter）

**功能：** 提供工具类、异常处理、统一响应封装

**主要内容：**
- `AssertUtil` - 断言工具类
- `JsonUtil` - JSON工具类
- `GlobalExceptionHandler` - 全局异常处理器（自动注册）
- `Result<T>` - 统一响应格式
- `ResultCode` - 响应码枚举

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-base</artifactId>
</dependency>
```

**自动配置：**
- ✅ `GlobalExceptionHandler` 自动注册，无需手动配置

---

### 2. framework-auth（认证授权Starter）

**功能：** 提供JWT认证、用户上下文管理

**主要内容：**
- `JwtUtil` - JWT工具类（自动注册）
- `JwtProperties` - JWT配置属性
- `UserContext` - 用户上下文
- `UserContextHolder` - 用户上下文持有者
- `@RequireLogin` - 需要登录注解
- `@RequirePermission` - 需要权限注解

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-auth</artifactId>
</dependency>
```

**配置示例：**
```yaml
jwt:
  secret: your-secret-key-here-must-be-at-least-256-bits
  expiration: 86400000  # 24小时（毫秒）
  token-prefix: Bearer 
```

**自动配置：**
- ✅ `JwtUtil` 自动注册并注入`JwtProperties`
- ✅ `JwtProperties` 自动绑定配置文件

---

### 3. framework-mybatis（数据库配置Starter）

**功能：** 提供MyBatis Plus配置、分页、自动填充

**主要内容：**
- `MybatisPlusConfig` - MyBatis Plus配置（自动注册）
- `MyMetaObjectHandler` - 元数据处理器（自动注册）
- 分页插件配置
- 自动填充创建时间、更新时间

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-mybatis</artifactId>
</dependency>
```

**自动配置：**
- ✅ 分页插件自动配置（最大1000条/页）
- ✅ 自动填充`createTime`、`updateTime`、`deleted`字段

---

### 4. framework-redis（Redis配置Starter）

**功能：** 提供Redis配置、序列化配置

**主要内容：**
- `RedisConfig` - Redis配置（自动注册）
- `RedisTemplate<String, Object>` - 自动配置的RedisTemplate
- Jackson JSON序列化

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-redis</artifactId>
</dependency>
```

**配置示例：**
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: your-password
      database: 0
```

**自动配置：**
- ✅ `RedisTemplate<String, Object>` 自动配置
- ✅ Key使用String序列化，Value使用Jackson JSON序列化

---

### 5. framework-json（JSON处理Starter）

**功能：** 提供Jackson配置、日期时间格式化

**主要内容：**
- `JacksonConfig` - Jackson配置（自动注册）
- `ObjectMapper` - 自动配置的ObjectMapper
- 日期时间格式化（yyyy-MM-dd HH:mm:ss）

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-json</artifactId>
</dependency>
```

**自动配置：**
- ✅ `ObjectMapper` 自动配置
- ✅ `LocalDateTime` 格式化为 `yyyy-MM-dd HH:mm:ss`
- ✅ `LocalDate` 格式化为 `yyyy-MM-dd`
- ✅ `LocalTime` 格式化为 `HH:mm:ss`
- ✅ 忽略未知属性
- ✅ 允许空对象

---

### 6. framework-oss（对象存储Starter）

**功能：** 提供阿里云OSS文件上传下载

**主要内容：**
- `OssService` - OSS服务（自动注册）
- `OssProperties` - OSS配置属性
- `OSS` - OSS客户端（自动注册）

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-oss</artifactId>
</dependency>
```

**配置示例：**
```yaml
oss:
  enabled: true  # 是否启用OSS（默认false）
  endpoint: oss-cn-hangzhou.aliyuncs.com
  access-key-id: your-access-key-id
  access-key-secret: your-access-key-secret
  bucket-name: your-bucket-name
  prefix: uploads/  # 文件前缀
  domain: https://your-domain.com  # 可选：自定义域名
```

**自动配置：**
- ✅ `OssService` 自动注册（需要配置`oss.enabled=true`）
- ✅ `OSS` 客户端自动创建
- ✅ 条件配置：只有启用时才注册

---

## 依赖关系

```
framework-base (基础，无依赖)
    ↑
    ├── framework-auth (依赖base)
    ├── framework-mybatis (依赖base)
    ├── framework-json (依赖base)
    ├── framework-oss (依赖base)
    └── framework-redis (依赖base + json)
```

## 使用建议

### 1. 按需引入
只引入需要的模块，避免不必要的依赖：
```xml
<!-- 只需要基础工具 -->
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-base</artifactId>
</dependency>

<!-- 需要JWT认证 -->
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-auth</artifactId>
</dependency>
```

### 2. 配置属性
在`application.yml`中配置相关属性即可，无需编写配置类。

### 3. 自定义配置
如果需要自定义配置，可以创建自己的配置类覆盖默认配置：
```java
@Configuration
public class MyCustomConfig {
    
    @Bean
    @Primary  // 优先使用自定义配置
    public ObjectMapper customObjectMapper() {
        // 自定义配置
        return new ObjectMapper();
    }
}
```

## 技术特点

1. **零业务依赖**：只依赖Spring Boot和第三方技术库
2. **开箱即用**：引入依赖即可使用，无需额外配置
3. **高度复用**：可直接复制到其他项目使用
4. **配置灵活**：支持通过properties/yml配置
5. **自动装配**：基于Spring Boot自动配置机制

## 常见问题

### Q: 为什么引入依赖后没有生效？
A: 确保你的启动类在正确的包路径下，Spring Boot会自动扫描`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`文件。

### Q: 如何禁用某个自动配置？
A: 在启动类上使用`@SpringBootApplication(exclude = XXXAutoConfiguration.class)`：
```java
@SpringBootApplication(exclude = OssAutoConfiguration.class)
public class Application {
    // ...
}
```

### Q: 配置类什么时候会被加载？
A: 当引入对应的starter依赖后，Spring Boot启动时会自动加载配置类并注册Bean。

