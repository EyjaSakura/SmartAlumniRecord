# Components 模块 - 带业务的公用模块

## 模块说明

Components模块是公共组件层，提供跨服务的公共业务组件。除了`component-common`（静态模块）外，其他子模块均支持**Spring Boot自动配置**。

## 自动配置特性

- `component-repository`：自动扫描Mapper接口
- `component-cache`：暂无需自动配置（只有常量定义）
- `component-common`：静态模块，不需要自动配置

## 子模块列表

### 1. component-common（通用业务组件 - 静态模块）

**定位：** 静态模块，不需要自动配置

**功能：** 提供基础实体类、枚举、常量、值对象

**主要内容：**
- `BaseEntity` - 基础实体类（包含id、createTime、updateTime等）
- `StatusEnum` - 状态枚举（启用/禁用）
- `GenderEnum` - 性别枚举
- `SystemConstants` - 系统常量
- `PageResult<T>` - 分页结果对象

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-common</artifactId>
</dependency>
```

**特点：**
- ❌ 无需自动配置
- ✅ 纯数据类和常量定义
- ✅ 可直接继承`BaseEntity`

**示例：**
```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_user")
public class UserEntity extends BaseEntity {
    private String username;
    private String password;
    // ... 其他字段
}
```

---

### 2. component-repository（数据访问层）

**定位：** 自动配置模块

**功能：** 提供数据库实体类和Mapper接口

**主要内容：**
- `UserEntity` - 用户实体类
- `UserMapper` - 用户Mapper接口
- `RepositoryAutoConfiguration` - 自动配置类（自动注册）

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-repository</artifactId>
</dependency>
```

**自动配置：**
- ✅ 自动扫描`com.szu.alumni.component.repository.mapper`包
- ✅ 所有继承`BaseMapper`的接口自动注册
- ✅ 无需手动配置`@MapperScan`

**使用示例：**
```java
@Service
@RequiredArgsConstructor
public class UserService {
    
    // 直接注入，无需额外配置
    private final UserMapper userMapper;
    
    public UserEntity getUserById(Long id) {
        return userMapper.selectById(id);
    }
}
```

**新增Mapper步骤：**
1. 在`com.szu.alumni.component.repository.entity`下创建实体类
2. 在`com.szu.alumni.component.repository.mapper`下创建Mapper接口
3. 继承`BaseMapper<实体类>`
4. 自动生效，无需其他配置

---

### 3. component-cache（缓存访问层）

**定位：** 无需自动配置

**功能：** 提供缓存相关的常量定义

**主要内容：**
- `CacheConstants` - 缓存键常量

**使用方式：**
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-cache</artifactId>
</dependency>
```

**特点：**
- ❌ 无需自动配置
- ✅ 只包含常量定义
- ✅ 依赖`framework-redis`获取Redis能力

**使用示例：**
```java
@Service
@RequiredArgsConstructor
public class CacheService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    public void setUserCache(Long userId, UserEntity user) {
        String key = CacheConstants.USER_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(key, user, 1, TimeUnit.HOURS);
    }
}
```

---

## 依赖关系

```
component-common (基础，依赖framework-base)
    ↑
    ├── component-repository (依赖common + framework-mybatis)
    └── component-cache (依赖common + framework-redis)
```

## 模块对比

| 特性 | component-common | component-repository | component-cache |
|------|-----------------|---------------------|-----------------|
| 自动配置 | ❌ 不需要 | ✅ 需要 | ❌ 不需要 |
| 配置内容 | - | Mapper扫描 | - |
| 主要内容 | 实体、枚举、常量 | 数据访问 | 缓存常量 |
| 使用方式 | 直接引用 | 注入使用 | 直接引用 |

## 使用建议

### 1. component-common必须引入
所有使用components的服务都需要引入`component-common`：
```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-common</artifactId>
</dependency>
```

### 2. 按需引入其他模块
- 需要数据库访问？引入`component-repository`
- 需要缓存常量？引入`component-cache`

### 3. 扩展实体类
新增业务实体时，继承`BaseEntity`：
```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_product")
public class ProductEntity extends BaseEntity {
    private String name;
    private BigDecimal price;
}
```

### 4. 扩展Mapper接口
新增Mapper时，继承`BaseMapper`并放在指定包下：
```java
package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.repository.entity.ProductEntity;

public interface ProductMapper extends BaseMapper<ProductEntity> {
    // 自动拥有CRUD方法
}
```

## 业务特点

与framework模块的区别：
- **framework**：纯技术框架，无业务属性
- **components**：包含业务实体和枚举，有业务属性

示例：
- ❌ framework不应包含`UserEntity`
- ✅ components可以包含`UserEntity`
- ❌ framework不应包含`StatusEnum`
- ✅ components可以包含`StatusEnum`

## 常见问题

### Q: 为什么Mapper接口注入失败？
A: 确保Mapper接口在`com.szu.alumni.component.repository.mapper`包下，并且引入了`component-repository`依赖。

### Q: 如何添加自定义SQL？
A: 在Mapper接口中定义方法，并使用`@Select/@Update`等注解：
```java
public interface UserMapper extends BaseMapper<UserEntity> {
    
    @Select("SELECT * FROM tb_user WHERE username = #{username}")
    UserEntity findByUsername(String username);
}
```

### Q: 为什么component-common不需要自动配置？
A: `component-common`只包含数据类、枚举和常量，不需要Spring管理，直接引用即可。

---

**版本：** v2.0  
**最后更新：** 2025年10月  
**架构类型：** 三层微服务架构 - 公共组件层

