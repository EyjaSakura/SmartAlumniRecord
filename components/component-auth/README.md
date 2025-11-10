# Component-Auth 权限组件

## 模块说明

`component-auth` 是智能校友录系统的权限校验组件，提供基于注解的权限校验功能。

## 功能特性

✅ **权限注解** - 提供 `@RequirePermission` 注解，支持方法级权限控制  
✅ **AOP切面** - 自动拦截带有权限注解的方法进行权限校验  
✅ **Redis缓存** - 从Redis获取用户权限信息，提高性能  
✅ **多权限支持** - 支持AND/OR逻辑的多权限校验  
✅ **自动配置** - 通过Spring Boot自动配置机制自动加载

## 核心组件

### 1. 权限注解 @RequirePermission

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {
    // 权限标识（对应 tb_permission.permission_code）
    String[] value();
    
    // 多个权限的逻辑关系（AND 或 OR）
    Logical logical() default Logical.AND;
}
```

### 2. 权限缓存服务 PermissionCacheService

提供从Redis获取用户权限的服务：

- `getUserPermissions(Long userId)` - 获取用户所有权限标识
- `hasPermission(Long userId, String permissionCode)` - 检查是否拥有指定权限
- `hasAnyPermission(Long userId, String... permissionCodes)` - 检查是否拥有任意权限（OR）
- `hasAllPermissions(Long userId, String... permissionCodes)` - 检查是否拥有所有权限（AND）
- `clearUserPermissions(Long userId)` - 清除用户权限缓存

### 3. 权限校验切面 PermissionAspect

自动拦截带有 `@RequirePermission` 注解的方法，进行权限校验：

- 从 `UserContextHolder` 获取当前用户ID
- 从Redis获取用户权限信息
- 根据注解配置进行权限校验
- 校验失败抛出 `BusinessException`（403 Forbidden）

## 使用指南

### 1. 添加依赖

在需要使用权限校验的模块中添加依赖：

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-auth</artifactId>
</dependency>
```

### 2. 使用权限注解

#### 2.1 单个权限校验

```java
@RestController
@RequestMapping("/api/posts")
public class PostController {
    
    /**
     * 发布帖子 - 需要 post:create 权限
     */
    @PostMapping
    @RequirePermission("post:create")
    public Result<Void> createPost(@RequestBody PostRequest request) {
        // 只有拥有 post:create 权限的用户才能访问
        postService.create(request);
        return Result.success();
    }
}
```

#### 2.2 多权限AND校验

```java
/**
 * 删除帖子 - 需要同时拥有 post:delete 和 post:manage 权限
 */
@DeleteMapping("/{id}")
@RequirePermission(value = {"post:delete", "post:manage"}, logical = Logical.AND)
public Result<Void> deletePost(@PathVariable Long id) {
    // 必须同时拥有两个权限才能访问
    postService.delete(id);
    return Result.success();
}
```

#### 2.3 多权限OR校验

```java
/**
 * 更新帖子 - 拥有 post:update 或 post:manage 权限之一即可
 */
@PutMapping("/{id}")
@RequirePermission(value = {"post:update", "post:manage"}, logical = Logical.OR)
public Result<Void> updatePost(@PathVariable Long id, @RequestBody PostRequest request) {
    // 拥有任意一个权限即可访问
    postService.update(id, request);
    return Result.success();
}
```

#### 2.4 类级别权限控制

```java
/**
 * 整个Controller都需要 admin:access 权限
 */
@RestController
@RequestMapping("/api/admin")
@RequirePermission("admin:access")
public class AdminController {
    
    @GetMapping("/users")
    public Result<List<User>> listUsers() {
        // 继承类级别的权限要求
        return Result.success(userService.list());
    }
    
    /**
     * 特定方法需要额外的权限
     */
    @DeleteMapping("/users/{id}")
    @RequirePermission("admin:user:delete")
    public Result<Void> deleteUser(@PathVariable Long id) {
        // 需要同时满足类级别和方法级别的权限
        userService.delete(id);
        return Result.success();
    }
}
```

### 3. 在Service层使用

权限注解不仅可以用在Controller层，也可以用在Service层：

```java
@Service
public class PostService {
    
    /**
     * 置顶帖子 - Service层权限控制
     */
    @RequirePermission("post:top")
    public void topPost(Long postId) {
        // Service层的权限控制
        // ...
    }
}
```

### 4. 手动检查权限

除了注解方式，也可以手动调用服务检查权限：

```java
@Service
@RequiredArgsConstructor
public class PostService {
    
    private final PermissionCacheService permissionCacheService;
    
    public void complexBusiness() {
        Long userId = UserContextHolder.getUserId();
        
        // 手动检查权限
        if (permissionCacheService.hasPermission(userId, "post:create")) {
            // 有权限的业务逻辑
        } else {
            // 无权限的处理
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }
}
```

### 5. 清除权限缓存

当用户权限发生变更（如角色变更、权限调整）时，需要清除缓存：

```java
@Service
@RequiredArgsConstructor
public class UserRoleService {
    
    private final PermissionCacheService permissionCacheService;
    
    public void updateUserRole(Long userId, List<Long> roleIds) {
        // 更新用户角色
        userRoleDao.updateUserRoles(userId, roleIds);
        
        // 清除权限缓存，下次访问时重新加载
        permissionCacheService.clearUserPermissions(userId);
    }
}
```

## 权限标识说明

权限标识对应数据库 `tb_permission` 表的 `permission_code` 字段，命名规范：

```
模块:操作
```

### 示例权限标识

| 权限标识 | 说明 |
|---------|------|
| `post:create` | 创建帖子 |
| `post:update` | 更新帖子 |
| `post:delete` | 删除帖子 |
| `post:top` | 置顶帖子 |
| `user:list` | 查看用户列表 |
| `user:update` | 更新用户 |
| `user:delete` | 删除用户 |
| `class:manage` | 管理班级 |
| `class:approve` | 审批入班申请 |

## 工作流程

```
1. 用户登录
   ↓
2. AuthService 生成 Token 和权限树
   ↓
3. 存储到 Redis (key: user:info:{userId}, value: LoginResponse)
   ↓
4. 用户请求带有 @RequirePermission 的接口
   ↓
5. PermissionAspect 拦截请求
   ↓
6. 从 UserContextHolder 获取用户ID
   ↓
7. 从 Redis 获取用户权限信息
   ↓
8. 校验权限
   ├─ 通过 → 执行业务方法
   └─ 失败 → 抛出 403 异常
```

## Redis存储结构

### Key格式

```
user:info:{userId}
```

### Value结构

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "zhangsan",
  "nickname": "张三",
  "avatar": "https://...",
  "permissionTree": [
    {
      "id": 10,
      "parentId": 0,
      "permissionCode": "post",
      "permissionName": "帖子管理",
      "children": [
        {
          "id": 11,
          "permissionCode": "post:create",
          "permissionName": "创建帖子"
        }
      ]
    }
  ]
}
```

## 异常处理

### 权限校验失败

当用户没有访问权限时，会抛出 `BusinessException`：

```java
throw new BusinessException(ResultCode.FORBIDDEN);  // 403
```

### 未登录

当用户未登录（UserContext为空）时：

```java
throw new BusinessException(ResultCode.UNAUTHORIZED);  // 401
```

## 注意事项

1. **登录后才能使用** - 权限校验依赖 `UserContextHolder`，必须在用户登录后才能使用
2. **及时清除缓存** - 当权限变更时，记得调用 `clearUserPermissions` 清除缓存
3. **权限粒度** - 建议按照功能模块划分权限，避免权限过于细碎或过于粗放
4. **性能考虑** - 权限信息从Redis读取，性能较好，但仍需注意Redis的可用性
5. **AOP代理** - 注解必须在Spring管理的Bean上才生效，直接 `new` 的对象不会触发AOP

## 性能优化

1. **Redis缓存** - 用户权限存储在Redis中，避免每次都查询数据库
2. **权限树扁平化** - 在获取权限时，将权限树扁平化为Set，提高查询效率
3. **切面优先级** - 权限切面设置了 `@Order(100)`，确保在用户上下文之后执行

## 与其他模块的关系

```
component-auth
  ├─ 依赖 component-common（通用DTO）
  ├─ 依赖 component-cache（Redis操作）
  ├─ 依赖 framework-auth（用户上下文）
  └─ 被业务模块引入（application-auth、application-community等）
```

## 扩展功能

### 未来可以扩展的功能

- [ ] 支持数据权限（如只能查看自己创建的数据）
- [ ] 支持动态权限（运行时动态添加/删除权限）
- [ ] 支持权限表达式（如 `hasRole('ADMIN') && hasPermission('post:delete')`）
- [ ] 支持IP白名单
- [ ] 支持时间段权限（如只能在工作时间访问）

## 示例代码

完整的使用示例参见：
- `application-auth` 模块的 `PermissionController`
- 文档：`docs/权限管理功能说明.md`

