# SmartAlumniRecord 项目结构说明

## 项目概述
项目名称：SmartAlumniRecord（智能校友档案系统）
这是一个基于Spring Boot的微服务架构项目，采用Maven多模块管理，包含校友管理、社交互动、AI智能分析等功能。

## 技术栈要求
- Java 21
- Spring Boot 3.x
- Spring Cloud Gateway（网关）
- MyBatis Plus（持久层）
- Redis（缓存）
- Jackson（JSON序列化）
- JWT（认证授权）
- COS（对象存储）
- Hutool（工具类库）
- Maven（项目构建）

## 整体架构设计

### 三层架构说明

本项目采用**三层架构**设计，职责清晰，易于维护：

1. **framework（基础框架层 - 基础Starter）**
    - 角色：提供基础设施和技术组件
    - 特点：纯技术性，不包含业务逻辑
    - 内容：工具类、配置、认证、数据库、Redis、OSS等基础能力

2. **components（公共组件层 - 带业务的公用模块）**
    - 角色：提供跨服务的公共业务组件
    - 特点：包含业务相关的实体、枚举、常量、数据访问层
    - 内容：通用实体类、数据库访问、缓存访问、业务枚举等

3. **application（应用服务层 - 核心业务）**
    - 角色：实现具体的业务功能和对外接口
    - 特点：包含完整的业务逻辑和Controller层
    - 内容：业务服务实现、接口定义、DTO、配置等

### 架构优点
1. **职责清晰**：三层架构各司其职，边界明确
2. **依赖合理**：单向依赖，避免循环依赖
3. **易于维护**：业务逻辑集中在application层，便于开发和维护
4. **代码复用**：framework提供通用技术能力，components提供公共业务组件
5. **灵活扩展**：新增业务服务只需添加application子模块
6. **适合规模**：适合中小型微服务项目，不过度设计

### 架构特点
- **业务内聚**：业务逻辑和接口在同一模块，开发效率更高
- **技术分离**：框架技术能力独立封装，便于升级和替换

## 详细模块结构要求

### 一、父工程（根目录）
```
SmartAlumniRecord/
├── pom.xml (packaging: pom, 包含所有子模块和依赖版本管理)
├── README.md
├── .gitignore
├── framework/ (基础框架层 - 技术Starter)
├── components/ (公共组件层 - 业务公用模块)
└── application/ (应用服务层 - 核心业务实现)
```

**父pom.xml要求：**
- groupId: com.szu.alumni
- artifactId: SmartAlumniRecord
- packaging: pom
- 包含统一的依赖版本管理（dependencyManagement）
- 声明所有子模块（modules）：framework、components、application
- 定义公共的build配置和插件

**依赖版本管理包括：**
- spring-boot: 3.4.x
- spring-cloud: 2024.x
- mybatis-plus: 3.5.x
- hutool: 5.8.x
- redisson: 3.31.x
- jwt: 0.12.x
- lombok
- mysql-connector-j
- 其他常用依赖

### 二、framework 模块（基础框架层 - 基础Starter）

**定位：** 纯技术组件，不包含任何业务逻辑，可复用到任何项目

**结构：**
```
framework/
├── pom.xml (packaging: pom)
├── framework-base/ (基础工具类 - 核心Starter)
│   ├── pom.xml
│   └── src/main/java/com/szu/alumni/framework/base/
│       ├── util/ (通用工具类：AssertUtil、JsonUtil等)
│       ├── exception/ (统一异常处理：BaseException、GlobalExceptionHandler)
│       └── response/ (统一响应封装：Result<T>、ResultCode)
├── framework-auth/ (认证授权Starter)
│   ├── pom.xml
│   └── src/main/java/com/szu/alumni/framework/auth/
│       ├── jwt/ (JWT工具类：JwtUtil、JwtProperties)
│       ├── context/ (用户上下文：UserContext、UserContextHolder)
│       └── annotation/ (权限注解：@RequireLogin、@RequirePermission)
├── framework-mybatis/ (数据库配置Starter)
│   ├── pom.xml
│   └── src/main/java/com/szu/alumni/framework/mybatis/
│       ├── config/ (MyBatis配置、分页配置)
│       └── handler/ (自动填充处理器：MyMetaObjectHandler)
├── framework-redis/ (Redis配置Starter)
│   ├── pom.xml
│   └── src/main/java/com/szu/alumni/framework/redis/
│       ├── config/ (Redis配置、Redisson配置)
│       └── util/ (Redis工具类)
├── framework-json/ (JSON处理Starter)
│   ├── pom.xml
│   └── src/main/java/com/szu/alumni/framework/json/
│       └── config/ (Jackson配置：JacksonConfig)
└── framework-cos/ (对象存储Starter)
    ├── pom.xml
    └── src/main/java/com/szu/alumni/framework/cos/
        ├── service/ (Cos服务接口：CosService)
        └── properties/ (Cos属性配置：CosProperties)
```

**技术特点：**
- 零业务依赖：只依赖Spring Boot和第三方技术库
- 开箱即用：引入依赖即可使用，无需额外配置
- 高度复用：可直接复制到其他项目使用
- 配置灵活：支持通过properties/yml配置

**依赖关系：**
- framework-base: 无依赖（最底层基础Starter）
- framework-auth: 依赖framework-base + JWT库
- framework-mybatis: 依赖framework-base + MyBatis Plus
- framework-redis: 依赖framework-base + Redisson
- framework-json: 依赖framework-base + Jackson
- framework-cos: 依赖framework-base + COS SDK

### 三、components 模块（公共组件层 - 带业务的公用模块）

**定位：** 包含业务相关的公共组件，可被多个application服务复用

**结构：**
```
components/
├── pom.xml (packaging: pom)
├── component-common/ (通用业务组件)
│   ├── pom.xml
│   └── src/main/java/com/szu/alumni/component/common/
│       ├── entity/ (基础实体类：BaseEntity - 包含id、创建时间等公共字段)
│       ├── enums/ (业务枚举：StatusEnum、GenderEnum等)
│       ├── constant/ (业务常量：SystemConstants等)
│       └── vo/ (通用值对象：PageResult等)
├── component-repository/ (数据访问层)
│   ├── pom.xml
│   └── src/main/java/com/szu/alumni/component/repository/
│       ├── entity/ (数据库实体类：UserEntity等 - 对应数据库表)
│       └── mapper/ (MyBatis Mapper接口：UserMapper等)
└── component-cache/ (缓存访问层)
    ├── pom.xml
    └── src/main/java/com/szu/alumni/component/cache/
        └── constant/ (缓存键常量：CacheConstants)
```

**业务特点：**
- 包含业务实体：如UserEntity、BaseEntity等业务模型
- 业务枚举定义：如状态枚举、性别枚举等业务相关枚举
- 数据访问封装：统一的Mapper接口和Entity实体
- 跨服务复用：多个application服务可共享这些组件
- 业务常量管理：集中管理业务常量和缓存键

**依赖关系：**
- component-common: 依赖framework-base（提供工具类和响应封装）
- component-repository: 依赖component-common、framework-mybatis
- component-cache: 依赖component-common、framework-redis

### 四、application 模块（应用服务层 - 核心业务）

**定位：** 实现具体的业务功能，包含业务逻辑和对外接口

**结构：**
```
application/
├── pom.xml (packaging: pom)
├── application-gateway/ (网关服务)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/szu/alumni/gateway/
│       │   └── GatewayApplication.java (启动类)
│       └── resources/
│           └── application.yml (网关配置、路由配置)
├── application-auth/ (认证服务 - 包含完整的认证业务)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/szu/alumni/application/auth/
│       │   ├── AuthApplication.java (启动类)
│       │   ├── controller/ (对外接口：AuthController)
│       │   ├── service/ (业务逻辑：AuthService)
│       │   └── dto/ (数据传输对象：LoginRequest、LoginResponse)
│       └── resources/
│           └── application.yml
├── application-community/ (社区服务 - 包含完整的社区业务)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/szu/alumni/application/community/
│       │   ├── CommunityApplication.java (启动类)
│       │   ├── controller/ (对外接口：CommunityController)
│       │   ├── service/ (业务逻辑：CommunityService)
│       │   └── dto/ (数据传输对象)
│       └── resources/
│           └── application.yml
└── application-agent/ (AI服务 - 包含完整的AI业务)
    ├── pom.xml
    └── src/main/
        ├── java/com/szu/alumni/application/agent/
        │   ├── AgentApplication.java (启动类)
        │   ├── controller/ (对外接口：AgentController)
        │   ├── service/ (业务逻辑：AgentService)
        │   └── dto/ (数据传输对象)
        └── resources/
            └── application.yml
```

**业务实现：**
- **Controller层**：接收HTTP请求，参数校验，调用Service层
- **Service层**：核心业务逻辑实现，数据处理，调用Mapper
- **DTO层**：请求响应对象，数据传输对象
- **配置层**：各服务的个性化配置

**依赖关系：**
- application-gateway: 依赖Spring Cloud Gateway
- application-auth: 依赖components全部模块、framework-auth、framework-mybatis
- application-community: 依赖components全部模块、framework-mybatis、framework-redis
- application-agent: 依赖component-common、framework-base

**业务特点：**
- 业务完整性：每个服务包含完整的Controller + Service + DTO
- 独立部署：每个服务可独立启动和部署
- 服务隔离：不同服务之间业务隔离，互不影响
- 灵活扩展：新增业务只需添加新的application子模块

## 模块依赖层级图
```
┌─────────────────────────────────────────┐
│   application (应用服务层 - 核心业务)    │
│   - application-auth (认证服务)          │
│   - application-agent (AI服务)           │
│   - application-community (社区服务)     │
└────────────────┬────────────────────────┘
                 │ 依赖
                 ↓
┌─────────────────────────────────────────┐
│ components (公共组件层 - 业务公用模块)   │
│   - component-common (通用组件)          │
│   - component-repository (数据访问)      │
│   - component-cache (缓存访问)           │
└────────────────┬────────────────────────┘
                 │ 依赖
                 ↓
┌─────────────────────────────────────────┐
│  framework (基础框架层 - 基础Starter)    │
│   - framework-base (基础工具)            │
│   - framework-auth (认证授权)            │
│   - framework-mybatis (数据库)           │
│   - framework-redis (缓存)               │
│   - framework-json (JSON)                │
│   - framework-cos (对象存储)             │
└─────────────────────────────────────────┘
```

**依赖原则：**
1. 单向依赖：上层依赖下层，下层不依赖上层
2. 避免循环：任何模块之间不存在循环依赖
3. 最小依赖：只依赖必需的模块，避免过度依赖

## 包命名规范
- 基础包名：`com.szu.alumni`
- framework模块：`com.szu.alumni.framework.{模块名}`
    - 例如：`com.szu.alumni.framework.base.util`
- components模块：`com.szu.alumni.component.{模块名}`
    - 例如：`com.szu.alumni.component.common.entity`
- application模块：`com.szu.alumni.application.{服务名}`
    - 例如：`com.szu.alumni.application.auth.service`
- gateway模块：`com.szu.alumni.gateway`

## 重要配置文件

### 1. 根目录.gitignore
```
target/
*.iml
.idea/
.DS_Store
logs/
```

### 2. 每个模块的pom.xml
- 继承父pom: `<parent>`
- 正确的groupId和artifactId
- 合理的依赖声明
- application模块需要spring-boot-maven-plugin

### 3. application模块的application.yml
- 服务端口配置
- 服务名称配置
- 数据库配置
- Redis配置
- 日志配置

## 代码规范要求

### 注释规范
1. 所有类必须有类注释（说明类的作用和责任）
2. 所有public方法必须有方法注释（说明参数、返回值）
3. 重要代码行上方添加注释说明原因
4. 使用中文注释，清晰易懂

### 编码规范
1. 使用Lombok简化代码（@Data、@Slf4j、@RequiredArgsConstructor等）
2. 统一异常处理（使用GlobalExceptionHandler）
3. 统一响应格式（Result<T>）
4. Controller层只做参数校验和调用Service层
5. Service层实现核心业务逻辑
6. Mapper层只做数据访问

### 分层规范
- **Controller层**：
    - 接收HTTP请求
    - 参数校验（@Valid、@Validated）
    - 调用Service层
    - 返回统一响应Result<T>

- **Service层**：
    - 核心业务逻辑实现
    - 事务控制（@Transactional）
    - 调用Mapper或其他Service
    - 异常处理和转换

- **Mapper层**：
    - 继承BaseMapper<T>
    - 只定义数据库操作
    - 不包含业务逻辑

## 开发顺序建议
1. 先创建父pom.xml（包含完整的dependencyManagement）
2. 创建framework各子模块（从framework-base开始）
3. 创建components各子模块（从component-common开始）
4. 创建application各服务模块（从application-auth开始）
5. 创建README.md和.gitignore

## 特殊说明

### 技术选型说明
1. **Java版本**：使用Java 21，充分利用最新特性
2. **Spring Boot版本**：3.4.x，支持最新特性
3. **网关**：使用Spring Cloud Gateway（不使用Zuul）
4. **ORM框架**：MyBatis Plus 3.5.x，提供丰富的CRUD方法
5. **缓存**：使用Redisson客户端，支持分布式锁等高级特性
6. **认证**：JWT 0.12.x，支持最新的安全标准

### 架构说明
1. **三层架构**：去除business层，简化项目结构
2. **业务完整性**：每个application服务包含完整的业务实现
3. **服务独立**：各服务可独立启动、部署、扩展
4. **统一标准**：所有服务使用统一的响应格式和异常处理

### API设计规范
1. **RESTful风格**：使用标准的HTTP方法（GET、POST、PUT、DELETE）
2. **统一响应**：所有接口返回Result<T>格式
3. **异常处理**：统一使用GlobalExceptionHandler处理
4. **参数校验**：使用@Valid/@Validated进行参数校验

### 扩展性说明
1. **服务间通信**：可后续集成OpenFeign实现服务调用
2. **配置中心**：预留Nacos配置中心接入
3. **注册中心**：预留Nacos服务注册发现
4. **链路追踪**：可集成Skywalking或Zipkin
5. **监控告警**：可集成Prometheus + Grafana

## 项目优势总结

### 相比四层架构的优势
1. **简化结构**：去除business层，降低30%的模块数量
2. **提升效率**：业务逻辑和接口在同一模块，开发效率提升
3. **便于维护**：更少的模块意味着更低的维护成本
4. **适合规模**：更适合中小型微服务项目

### 架构价值
1. **清晰分层**：技术框架、公共组件、业务服务三层清晰
2. **高内聚低耦合**：各层职责明确，依赖关系简单
3. **易于扩展**：新增服务只需添加application子模块
4. **便于测试**：各层可独立测试，提高测试覆盖率

### 适用场景
- ✅ 中小型微服务项目
- ✅ 快速迭代的业务系统
- ✅ 团队规模5-20人
- ✅ 业务服务数量5-15个
- ❌ 超大型复杂业务（建议使用DDD架构）
- ❌ 单体应用（建议使用分包结构）

## 架构演进历程

### 从四层到三层的演进
**原架构（四层）：**
```
framework → components → business → application
```
- business层独立存在，只包含Service和DTO
- application层只包含Controller
- 业务逻辑和接口分离在两个模块

**新架构（三层）：**
```
framework → components → application
```
- application层包含完整的Controller + Service + DTO
- 业务逻辑和接口内聚在同一模块

**演进理由：**
1. **减少模块数量**：从4层简化到3层，降低复杂度
2. **提高开发效率**：业务代码集中，修改更方便
3. **符合微服务理念**：每个服务是独立完整的业务单元
4. **降低维护成本**：更少的模块意味着更少的依赖管理

### 各层职责对比

| 层级 | 原四层架构 | 新三层架构 | 优化点 |
|------|-----------|-----------|--------|
| framework | 纯技术框架 | 纯技术框架 | 无变化 |
| components | 公共组件 | 公共组件 + 业务实体 | 强化业务属性 |
| application | 接口层 | 接口层 + 业务逻辑 | **增强职责** |


---

**文档版本：** v2.0  
**最后更新：** 2025年10月  
**架构类型：** 三层微服务架构（Framework + Components + Application）
