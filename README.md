# SmartAlumniRecord - 智能校友档案系统

## 项目简介

SmartAlumniRecord 是一个基于 Spring Boot 3.x 的微服务架构项目，采用 Maven 多模块管理，提供校友管理、社交互动、AI 智能分析等功能。

## 技术栈

- **Java**: 21
- **Spring Boot**: 3.2.0
- **Spring Cloud**: 2023.0.0
- **Spring Cloud Gateway**: 网关服务
- **MyBatis Plus**: 3.5.5 (持久层框架)
- **Redis**: 缓存中间件
- **Redisson**: 分布式锁
- **MySQL**: 数据库
- **Druid**: 数据库连接池
- **JWT**: 认证授权
- **Jackson**: JSON 序列化
- **Hutool**: 工具类库
- **Lombok**: 简化代码
- **MapStruct**: 对象转换
- **Aliyun OSS**: 对象存储
- **SpringDoc**: API 文档

## 项目结构

```
SmartAlumniRecord/
├── framework/              # 基础框架层
│   ├── framework-base/    # 基础工具类
│   ├── framework-auth/    # 认证授权
│   ├── framework-mybatis/ # 数据库配置
│   ├── framework-redis/   # Redis配置
│   ├── framework-json/    # JSON处理
│   └── framework-oss/     # 对象存储
├── components/             # 公共组件层
│   ├── component-common/     # 公共模块
│   ├── component-repository/ # 数据访问层
│   └── component-cache/      # 缓存访问层
├── business/               # 业务逻辑层
│   ├── business-auth/       # 认证业务
│   ├── business-agent/      # AI智能服务
│   ├── business-community/  # 社区/发帖业务
│   └── business-alumni/     # 校友管理业务
└── application/            # 应用服务层
    ├── application-gateway/   # 网关服务
    ├── application-auth/      # 认证服务
    ├── application-community/ # 社区服务
    └── application-agent/     # AI服务
```

## 模块说明

### framework (基础框架层)
提供基础的技术能力支撑，包括工具类、认证授权、数据库配置、缓存配置等。

- **framework-base**: 基础工具类、统一异常处理、统一响应封装
- **framework-auth**: JWT工具、用户上下文、认证拦截器、权限注解
- **framework-mybatis**: MyBatis配置、分页配置、类型处理器、自动填充
- **framework-redis**: Redis配置、序列化配置、Redis工具类
- **framework-json**: Jackson配置、自定义序列化器
- **framework-oss**: OSS配置、文件上传服务

### components (公共组件层)
提供业务相关的公共组件，包括通用模型、数据访问、缓存访问等。

- **component-common**: 基础实体类、通用枚举、常量定义、业务异常类
- **component-repository**: 数据库实体类、Mapper接口、数据传输对象
- **component-cache**: 缓存服务接口和实现、缓存键常量

### business (业务逻辑层)
实现具体的业务逻辑，每个模块对应一个业务领域。

- **business-auth**: 登录、注册、权限管理业务
- **business-agent**: AI调用服务、第三方AI接口集成
- **business-community**: 帖子、评论、点赞业务
- **business-alumni**: 校友档案管理业务

### application (应用服务层)
可独立部署的微服务应用，对外提供HTTP接口。

- **application-gateway**: API网关，路由转发、认证鉴权、限流熔断
- **application-auth**: 认证服务，提供登录注册接口
- **application-community**: 社区服务，提供帖子相关接口
- **application-agent**: AI服务，提供AI功能接口

## 依赖关系

```
application (应用层)
    ↓ 依赖
business (业务层)
    ↓ 依赖
components (组件层)
    ↓ 依赖
framework (框架层)
```

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+

### 编译项目

```bash
mvn clean install
```

### 启动服务

1. 启动网关服务
```bash
cd application/application-gateway
mvn spring-boot:run
```

2. 启动认证服务
```bash
cd application/application-auth
mvn spring-boot:run
```

3. 启动社区服务
```bash
cd application/application-community
mvn spring-boot:run
```

4. 启动AI服务
```bash
cd application/application-agent
mvn spring-boot:run
```

## 开发规范

1. **代码注释**: 所有类和方法必须有中文注释，重要代码行上方添加注释说明
2. **命名规范**: 使用驼峰命名法，类名大驼峰，方法名/变量名小驼峰
3. **分层规范**: Controller层只做参数校验和调用业务层，业务逻辑在Service层实现
4. **异常处理**: 使用统一异常处理（@RestControllerAdvice）
5. **响应格式**: 统一使用Result<T>包装响应数据
6. **代码简化**: 使用Lombok简化代码（@Data、@Slf4j等）
7. **API风格**: 统一使用Restful风格的API

## 配置说明

### 数据库配置
在各服务的 `application.yml` 中配置数据库连接信息。

### Redis配置
在各服务的 `application.yml` 中配置Redis连接信息。

### OSS配置
在 `framework-oss` 模块中配置对象存储信息。

## API文档

启动服务后访问：`http://localhost:{port}/swagger-ui.html`

## 联系方式

- 项目负责人: [Your Name]
- 邮箱: [Your Email]

## 许可证

本项目采用 MIT 许可证。

