# Component-Auth 权限组件使用指南

## 一、快速开始

### 1.1 添加依赖

在需要使用权限校验的模块（如 `application-community`）的 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-auth</artifactId>
</dependency>
```

### 1.2 使用权限注解

在Controller或Service方法上添加 `@RequirePermission` 注解：

```java
@RestController
@RequestMapping("/api/posts")
public class PostController {
    
    @PostMapping
    @RequirePermission("post:create")
    public Result<Void> createPost(@RequestBody PostRequest request) {
        // 只有拥有 post:create 权限的用户才能访问此接口
        postService.create(request);
        return Result.success();
    }
}
```

## 二、详细说明

### 2.1 权限注解参数

```java
@RequirePermission(
    value = {"post:create", "post:manage"},  // 权限标识数组
    logical = Logical.AND                     // 逻辑关系：AND 或 OR
)
```

- **value**: 权限标识数组，对应数据库 `tb_permission.permission_code` 字段
- **logical**: 多个权限的逻辑关系
  - `Logical.AND`: 必须拥有所有权限（默认值）
  - `Logical.OR`: 拥有任意一个权限即可

### 2.2 使用场景示例

#### 场景1：单个权限

```java
/**
 * 创建帖子 - 需要 post:create 权限
 */
@PostMapping
@RequirePermission("post:create")
public Result<Void> createPost(@RequestBody PostRequest request) {
    postService.create(request);
    return Result.success();
}
```

#### 场景2：多个权限（AND逻辑）

```java
/**
 * 删除帖子 - 需要同时拥有 post:delete 和 post:manage 权限
 */
@DeleteMapping("/{id}")
@RequirePermission(value = {"post:delete", "post:manage"}, logical = Logical.AND)
public Result<Void> deletePost(@PathVariable Long id) {
    postService.delete(id);
    return Result.success();
}
```

#### 场景3：多个权限（OR逻辑）

```java
/**
 * 更新帖子 - 拥有 post:update 或 post:manage 之一即可
 */
@PutMapping("/{id}")
@RequirePermission(value = {"post:update", "post:manage"}, logical = Logical.OR)
public Result<Void> updatePost(@PathVariable Long id, @RequestBody PostRequest request) {
    postService.update(id, request);
    return Result.success();
}
```

#### 场景4：类级别权限

```java
/**
 * 整个Controller都需要基础权限
 */
@RestController
@RequestMapping("/api/admin")
@RequirePermission("admin:access")
public class AdminController {
    
    // 所有方法都需要 admin:access 权限
    
    @GetMapping("/users")
    public Result<List<User>> listUsers() {
        return Result.success(userService.list());
    }
}
```

### 2.3 手动权限检查

除了注解方式，也可以在代码中手动检查权限：

```java
@Service
@RequiredArgsConstructor
public class PostService {
    
    private final PermissionCacheService permissionCacheService;
    
    public void complexLogic() {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        
        // 检查单个权限
        boolean hasPermission = permissionCacheService.hasPermission(userId, "post:create");
        
        // 检查多个权限（OR）
        boolean hasAnyPermission = permissionCacheService.hasAnyPermission(
            userId, "post:update", "post:manage"
        );
        
        // 检查多个权限（AND）
        boolean hasAllPermissions = permissionCacheService.hasAllPermissions(
            userId, "post:delete", "post:manage"
        );
        
        if (!hasPermission) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        // 业务逻辑...
    }
}
```

### 2.4 清除权限缓存

当用户权限发生变更时（如角色调整、权限修改），需要清除缓存：

```java
@Service
@RequiredArgsConstructor
public class PermissionManageService {
    
    private final PermissionCacheService permissionCacheService;
    
    /**
     * 更新用户角色后，清除权限缓存
     */
    public void updateUserRole(Long userId, List<Long> roleIds) {
        // 更新角色
        userRoleService.update(userId, roleIds);
        
        // 清除缓存，下次访问时会重新从数据库加载
        permissionCacheService.clearUserPermissions(userId);
        
        log.info("用户角色已更新，权限缓存已清除：userId={}", userId);
    }
}
```

## 三、权限标识规范

### 3.1 命名规范

权限标识采用 `模块:操作` 的格式：

```
<模块>:<操作>
```

### 3.2 常用权限示例

#### 帖子模块

| 权限标识 | 说明 |
|---------|------|
| `post:list` | 查看帖子列表 |
| `post:create` | 创建帖子 |
| `post:update` | 更新帖子 |
| `post:delete` | 删除帖子 |
| `post:like` | 点赞帖子 |
| `post:comment` | 评论帖子 |
| `post:top` | 置顶帖子 |

#### 用户模块

| 权限标识 | 说明 |
|---------|------|
| `user:list` | 查看用户列表 |
| `user:create` | 创建用户 |
| `user:update` | 更新用户 |
| `user:delete` | 删除用户 |

#### 班级模块

| 权限标识 | 说明 |
|---------|------|
| `class:list` | 查看班级列表 |
| `class:create` | 创建班级 |
| `class:update` | 更新班级 |
| `class:delete` | 删除班级 |
| `class:join` | 加入班级 |
| `class:approve` | 审批入班申请 |

#### 活动模块

| 权限标识 | 说明 |
|---------|------|
| `activity:list` | 查看活动列表 |
| `activity:create` | 创建活动 |
| `activity:update` | 更新活动 |
| `activity:delete` | 删除活动 |
| `activity:join` | 报名参加活动 |

## 四、工作原理

### 4.1 权限存储

用户登录时，系统会：
1. 生成Token
2. 查询用户的所有权限（权限树）
3. 将用户信息和权限树存储到Redis

```java
// Redis Key格式
String key = "user:info:" + userId;

// Redis Value（LoginResponse对象）
{
  "token": "...",
  "userId": 1,
  "username": "zhangsan",
  "permissionTree": [...]  // 权限树
}
```

### 4.2 权限校验流程

```
1. 用户请求接口（带有 @RequirePermission 注解）
   ↓
2. PermissionAspect 拦截
   ↓
3. 从 UserContextHolder 获取当前用户ID
   ↓
4. 从 Redis 获取用户权限信息（user:info:{userId}）
   ↓
5. 将权限树扁平化为 Set<String>
   ↓
6. 检查用户是否拥有所需权限
   ├─ 通过 → 执行业务方法
   └─ 失败 → 抛出 403 异常
```

### 4.3 异常处理

- **401 UNAUTHORIZED**: 用户未登录（UserContext为空）
- **403 FORBIDDEN**: 用户已登录但无权限访问

```java
// 全局异常处理器会捕获并返回统一格式
{
  "code": 403,
  "message": "权限不足，拒绝访问",
  "timestamp": 1699600000000
}
```

## 五、最佳实践

### 5.1 权限粒度设计

✅ **推荐**：按功能模块划分权限

```java
@RequirePermission("post:create")   // 清晰明确
@RequirePermission("post:update")
@RequirePermission("post:delete")
```

❌ **不推荐**：权限过于细碎

```java
@RequirePermission("post:create:image")      // 太细碎
@RequirePermission("post:create:video")
@RequirePermission("post:create:text")
```

### 5.2 组合权限使用

对于复杂操作，可以使用OR逻辑：

```java
// 管理员或帖子作者可以删除
@RequirePermission(value = {"post:delete", "post:owner"}, logical = Logical.OR)
```

### 5.3 性能优化

1. **合理设置缓存过期时间**：默认7天，可根据实际情况调整
2. **及时清除缓存**：权限变更后立即清除
3. **避免频繁权限检查**：在Service层统一检查，避免在循环中检查

### 5.4 安全建议

1. **最小权限原则**：只授予必要的权限
2. **定期审计**：定期检查用户权限是否合理
3. **敏感操作**：对敏感操作使用AND逻辑，需要多个权限
4. **日志记录**：记录权限校验失败的日志，便于安全审计

## 六、常见问题

### Q1: 权限注解不生效？

**可能原因**：
1. 方法不是public
2. 直接 `new` 对象调用，没有通过Spring容器
3. 同类内部调用（AOP自调用问题）

**解决方案**：
- 确保方法是public
- 通过Spring注入的Bean调用
- 避免同类内部直接调用

### Q2: 权限缓存不更新？

**解决方案**：
```java
// 权限变更后调用
permissionCacheService.clearUserPermissions(userId);
```

### Q3: 如何实现数据权限？

当前组件主要实现功能权限，数据权限需要在业务层实现：

```java
@Service
public class PostService {
    
    public void deletePost(Long postId) {
        Long userId = UserContextHolder.getUserId();
        Post post = postDao.getById(postId);
        
        // 数据权限：只能删除自己的帖子
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        postDao.deleteById(postId);
    }
}
```

### Q4: 如何处理超级管理员？

可以在切面中添加超级管理员判断：

```java
// 方式1：在数据库中给超级管理员分配所有权限
// 方式2：在切面中特殊处理（不推荐，会破坏统一性）
```

## 七、完整示例

### 示例1：帖子管理接口

```java
@Slf4j
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    
    private final PostService postService;
    
    /**
     * 查看帖子列表 - 公开接口，无需权限
     */
    @GetMapping
    public Result<List<Post>> listPosts() {
        return Result.success(postService.list());
    }
    
    /**
     * 发布帖子 - 需要 post:create 权限
     */
    @PostMapping
    @RequirePermission("post:create")
    public Result<Void> createPost(@RequestBody PostRequest request) {
        Long userId = UserContextHolder.getUserId();
        postService.create(userId, request);
        return Result.success();
    }
    
    /**
     * 更新帖子 - 需要 post:update 权限
     */
    @PutMapping("/{id}")
    @RequirePermission("post:update")
    public Result<Void> updatePost(@PathVariable Long id, @RequestBody PostRequest request) {
        postService.update(id, request);
        return Result.success();
    }
    
    /**
     * 删除帖子 - 需要 post:delete 或 post:manage 权限
     */
    @DeleteMapping("/{id}")
    @RequirePermission(value = {"post:delete", "post:manage"}, logical = Logical.OR)
    public Result<Void> deletePost(@PathVariable Long id) {
        postService.delete(id);
        return Result.success();
    }
    
    /**
     * 置顶帖子 - 需要 post:top 权限
     */
    @PostMapping("/{id}/top")
    @RequirePermission("post:top")
    public Result<Void> topPost(@PathVariable Long id) {
        postService.top(id);
        return Result.success();
    }
}
```

### 示例2：权限变更后清除缓存

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthManageService {
    
    private final UserRoleDao userRoleDao;
    private final PermissionCacheService permissionCacheService;
    
    /**
     * 给用户分配角色
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignRoleToUser(Long userId, Long roleId) {
        // 创建用户角色关联
        UserRoleEntity userRole = UserRoleEntity.builder()
                .userId(userId)
                .roleId(roleId)
                .build();
        
        // 保存到数据库
        userRoleDao.save(userRole);
        
        // 清除权限缓存
        permissionCacheService.clearUserPermissions(userId);
        
        log.info("用户角色分配成功，权限缓存已清除：userId={}, roleId={}", userId, roleId);
    }
    
    /**
     * 移除用户角色
     */
    @Transactional(rollbackFor = Exception.class)
    public void removeRoleFromUser(Long userId, Long roleId) {
        // 删除用户角色关联
        userRoleDao.lambdaUpdate()
                .eq(UserRoleEntity::getUserId, userId)
                .eq(UserRoleEntity::getRoleId, roleId)
                .remove();
        
        // 清除权限缓存
        permissionCacheService.clearUserPermissions(userId);
        
        log.info("用户角色移除成功，权限缓存已清除：userId={}, roleId={}", userId, roleId);
    }
}
```

## 八、总结

`component-auth` 组件提供了简洁、强大的权限校验功能：

✅ **易于使用** - 一个注解即可完成权限控制  
✅ **高性能** - 基于Redis缓存，响应迅速  
✅ **灵活配置** - 支持AND/OR逻辑，满足各种场景  
✅ **自动集成** - Spring Boot自动配置，开箱即用

建议在所有需要权限控制的接口上添加 `@RequirePermission` 注解，确保系统安全。

