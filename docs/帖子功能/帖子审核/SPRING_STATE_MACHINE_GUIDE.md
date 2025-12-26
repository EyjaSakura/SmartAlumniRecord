# Spring State Machine 帖子审核系统使用指南

## 📚 概述

本系统使用 **Spring State Machine 4.0.1** 框架实现帖子审核状态机，提供完整的状态流转管理和事件驱动机制。

## 🏗️ 架构组成

### 1. 核心组件

| 组件 | 说明 | 文件 |
|------|------|------|
| **状态枚举** | 定义所有帖子状态 | `PostStatusEnum.java` |
| **事件枚举** | 定义所有触发事件 | `PostEventEnum.java` |
| **状态机配置** | 配置状态转换规则 | `PostStateMachineConfig.java` |
| **状态机处理器** | 管理状态机生命周期 | `PostStateMachineHandler.java` |
| **事件监听器** | 监听状态转换执行业务 | `PostStateMachineEventListener.java` |
| **审核服务** | 提供审核业务接口 | `PostModerationService.java` |

### 2. 依赖配置

```xml
<dependency>
    <groupId>org.springframework.statemachine</groupId>
    <artifactId>spring-statemachine-starter</artifactId>
    <version>4.0.1</version>
</dependency>
```

## 🔄 状态流转规则

### 状态定义

| 状态 | 枚举值 | 描述 |
|------|--------|------|
| REVIEWING | 3 | 审核中（初始状态） |
| NORMAL | 1 | 正常（审核通过） |
| BLOCKED | 2 | 已屏蔽（违规内容） |
| DELETED | 0 | 已删除（终态） |

### 事件定义

| 事件 | 说明 | 使用场景 |
|------|------|---------|
| SUBMIT | 提交审核 | 帖子发布时 |
| APPROVE | 审核通过 | 自动审核通过 |
| BLOCK | 审核屏蔽 | 自动审核发现违规 |
| MANUAL_REVIEW | 待人工复核 | 疑似违规，需人工判断 |
| MANUAL_APPROVE | 人工审核通过 | 管理员审核通过 |
| MANUAL_BLOCK | 人工审核屏蔽 | 管理员审核屏蔽 |
| DELETE | 删除 | 删除帖子 |

### 状态转换矩阵

| 当前状态 | 触发事件 | 目标状态 | 转换类型 |
|---------|---------|---------|---------|
| REVIEWING | APPROVE | NORMAL | 外部转换 |
| REVIEWING | BLOCK | BLOCKED | 外部转换 |
| REVIEWING | MANUAL_REVIEW | REVIEWING | 内部转换 |
| NORMAL | BLOCK | BLOCKED | 外部转换 |
| NORMAL | MANUAL_BLOCK | BLOCKED | 外部转换 |
| NORMAL | DELETE | DELETED | 外部转换 |
| BLOCKED | MANUAL_APPROVE | NORMAL | 外部转换 |
| BLOCKED | DELETE | DELETED | 外部转换 |

## 🚀 使用示例

### 1. 发布帖子（自动审核）

```java
@Service
public class PostServiceImpl implements PostService {
    
    @Resource
    private PostModerationService postModerationService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPost(PostPublishRequest request) {
        // 1. 构建帖子实体，状态设置为 REVIEWING（审核中）
        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setStatus(PostStatusEnum.REVIEWING);

        // 2. 保存到数据库
        postDao.save(postEntity);

        // 3. 触发异步审核（使用状态机）
        postModerationService.moderatePostAsync(postEntity);
        
        return postEntity.getId();
    }
}
```

### 2. 人工审核通过

```java
@RestController
@RequestMapping("/community/posts/moderation")
public class PostModerationController {
    
    @Resource
    private PostModerationService postModerationService;
    
    @PostMapping("/{postId}/approve")
    public Result<String> manualApprove(
            @PathVariable Long postId,
            @RequestParam(required = false) String reason) {
        
        Long operatorId = UserContextHolder.getUserId();
        
        // 触发人工审核通过
        postModerationService.manualApprove(postId, operatorId, reason);
        
        return Result.success("审核通过");
    }
}
```

### 3. 状态机处理流程

```java
@Component
public class PostStateMachineHandler {
    
    /**
     * 处理帖子状态变更事件
     */
    public boolean handleEventWithState(Long postId, 
                                        PostStatusEnum sourceStatus, 
                                        PostEventEnum event) {
        // 1. 从缓存获取或创建状态机实例
        StateMachine<PostStatusEnum, PostEventEnum> stateMachine = 
                getOrCreateStateMachine(postId, sourceStatus);

        // 2. 构建消息
        Message<PostEventEnum> message = MessageBuilder
                .withPayload(event)
                .setHeader("postId", postId)
                .build();

        // 3. 发送事件到状态机
        boolean result = stateMachine.sendEvent(message);

        // 4. 持久化状态到数据库
        if (result) {
            PostStatusEnum newStatus = stateMachine.getState().getId();
            updatePostStatus(postId, newStatus);
        }

        return result;
    }
    
    /**
     * 获取或创建状态机实例（支持缓存）
     */
    private StateMachine<PostStatusEnum, PostEventEnum> getOrCreateStateMachine(
            Long postId, PostStatusEnum status) {
        
        return stateMachineCache.computeIfAbsent(postId, k -> {
            // 创建状态机
            StateMachine<PostStatusEnum, PostEventEnum> machine = 
                    postStateMachineFactory.getStateMachine(String.valueOf(postId));

            // 重置到当前状态
            machine.stopReactively().block();
            machine.getStateMachineAccessor()
                    .doWithAllRegions(sma -> {
                        sma.resetStateMachineReactively(
                                new DefaultStateMachineContext<>(status, null, null, null)
                        ).block();
                    });
            machine.startReactively().block();

            return machine;
        });
    }
}
```

## 🎯 状态机配置详解

### 1. 配置类

```java
@Configuration
@EnableStateMachineFactory(name = "postStateMachineFactory")
public class PostStateMachineConfig 
        extends StateMachineConfigurerAdapter<PostStatusEnum, PostEventEnum> {

    /**
     * 配置状态
     */
    @Override
    public void configure(StateMachineStateConfigurer<PostStatusEnum, PostEventEnum> states) 
            throws Exception {
        states
                .withStates()
                .initial(PostStatusEnum.REVIEWING)  // 初始状态
                .states(EnumSet.allOf(PostStatusEnum.class))  // 所有状态
                .end(PostStatusEnum.DELETED);  // 终态
    }

    /**
     * 配置状态转换
     */
    @Override
    public void configure(StateMachineTransitionConfigurer<PostStatusEnum, PostEventEnum> transitions) 
            throws Exception {
        transitions
                // 外部转换：状态会改变
                .withExternal()
                    .source(PostStatusEnum.REVIEWING)
                    .target(PostStatusEnum.NORMAL)
                    .event(PostEventEnum.APPROVE)
                .and()
                
                // 内部转换：状态不改变
                .withInternal()
                    .source(PostStatusEnum.REVIEWING)
                    .event(PostEventEnum.MANUAL_REVIEW);
    }

    /**
     * 配置监听器
     */
    @Override
    public void configure(StateMachineConfigurationConfigurer<PostStatusEnum, PostEventEnum> config) 
            throws Exception {
        config
                .withConfiguration()
                .autoStartup(true)  // 自动启动
                .listener(stateMachineListener());  // 注册监听器
    }
}
```

### 2. 事件监听器

使用注解方式监听特定的状态转换：

```java
@Component
@WithStateMachine(name = "postStateMachineFactory")
public class PostStateMachineEventListener {
    
    /**
     * 监听：审核中 -> 正常
     */
    @OnTransition(source = "REVIEWING", target = "NORMAL")
    public void onApprove(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        log.info("审核通过：帖子ID={}", postId);
        
        // TODO: 发送通知、更新缓存、统计数据
    }
    
    /**
     * 监听：审核中 -> 已屏蔽
     */
    @OnTransition(source = "REVIEWING", target = "BLOCKED")
    public void onBlock(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        log.warn("审核屏蔽：帖子ID={}", postId);
        
        // TODO: 发送通知、更新缓存、记录违规
    }
}
```

## 📊 状态机缓存机制

### 缓存策略

```java
// 使用 ConcurrentHashMap 缓存状态机实例
private final ConcurrentMap<Long, StateMachine<PostStatusEnum, PostEventEnum>> stateMachineCache = 
        new ConcurrentHashMap<>();

// 优点：
// 1. 避免频繁创建状态机实例，提升性能
// 2. 保持状态机上下文，支持连续操作
// 3. 线程安全，支持高并发

// 注意事项：
// 1. 需要定期清理长时间未使用的实例
// 2. 帖子删除时清除对应的缓存
// 3. 应用关闭时清理所有缓存
```

### 缓存管理

```java
// 清除指定帖子的状态机缓存
postStateMachineHandler.clearStateMachineCache(postId);

// 清除所有状态机缓存
postStateMachineHandler.clearAllStateMachineCache();

// 获取缓存数量
int size = postStateMachineHandler.getCacheSize();
```

## 🔍 最佳实践

### 1. 状态转换前验证

```java
// 在业务层验证状态转换的合法性
PostEntity postEntity = postDao.getById(postId);
if (postEntity.getStatus() != PostStatusEnum.REVIEWING) {
    throw new BusinessException("当前状态不允许此操作");
}
```

### 2. 异步审核

```java
// 使用 CacheAsyncHelper 异步执行审核，避免阻塞主流程
cacheAsyncHelper.delayExecute(() -> {
    PostEventEnum event = moderatePost(postEntity);
    triggerStateMachine(postEntity.getId(), event);
}, 100);
```

### 3. 事务管理

```java
@Transactional(rollbackFor = Exception.class)
public void manualApprove(Long postId, Long operatorId, String reason) {
    // 状态转换和数据库更新在同一事务中
    boolean success = postStateMachineHandler.handleEventWithState(
            postId, currentStatus, PostEventEnum.MANUAL_APPROVE, operatorId, reason);
    
    if (!success) {
        throw new BusinessException("状态转换失败");
    }
}
```

### 4. 错误处理

```java
try {
    PostEventEnum event = tencentCloudClient.moderatePost(postEntity);
    triggerStateMachine(postEntity.getId(), event);
} catch (Exception e) {
    log.error("审核失败：{}", e.getMessage());
    // 审核失败时，触发人工复核事件
    triggerStateMachine(postEntity.getId(), PostEventEnum.MANUAL_REVIEW);
}
```

## 🧪 测试建议

### 单元测试

```java
@SpringBootTest
class PostStateMachineTest {
    
    @Resource
    private PostStateMachineHandler stateMachineHandler;
    
    @Test
    void testApprove() {
        // 测试审核通过
        boolean result = stateMachineHandler.handleEventWithState(
                1L, 
                PostStatusEnum.REVIEWING, 
                PostEventEnum.APPROVE
        );
        assertTrue(result);
    }
}
```

### 集成测试

```java
@Test
void testFullWorkflow() {
    // 1. 发布帖子
    Long postId = postService.publishPost(request);
    
    // 2. 等待异步审核
    Thread.sleep(1000);
    
    // 3. 验证状态
    PostEntity post = postDao.getById(postId);
    assertTrue(post.getStatus() == PostStatusEnum.NORMAL 
            || post.getStatus() == PostStatusEnum.BLOCKED);
}
```

## 📝 注意事项

1. **状态机工厂模式**：使用 `@EnableStateMachineFactory` 而不是 `@EnableStateMachine`，因为需要为每个帖子创建独立的状态机实例

2. **状态同步**：状态机实例需要与数据库状态同步，通过 `resetStateMachine` 实现

3. **缓存管理**：合理管理状态机缓存，避免内存泄漏

4. **异步处理**：审核操作异步执行，不阻塞用户请求

5. **事务一致性**：状态转换和数据库更新在同一事务中，保证数据一致性

## 🔗 相关资源

- [Spring State Machine官方文档](https://docs.spring.io/spring-statemachine/docs/4.0.1/reference/)
- [架构设计文档](ARCHITECTURE.md)
- [API接口文档](http://localhost:8080/swagger-ui.html)

---

**版本**: 1.0.0  
**更新时间**: 2025-12-20  
**作者**: SmartAlumniRecord Team

