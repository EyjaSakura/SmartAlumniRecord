# 帖子审核状态机系统架构

## 📐 系统架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                         用户层 (User Layer)                      │
├─────────────────────────────────────────────────────────────────┤
│  PostController          │  PostModerationController            │
│  - publishPost()         │  - manualApprove()                   │
│  - getPostDetail()       │  - manualBlock()                     │
└──────────────┬───────────┴──────────────┬───────────────────────┘
               │                          │
               ▼                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                        服务层 (Service Layer)                    │
├─────────────────────────────────────────────────────────────────┤
│  PostService             │  PostModerationService               │
│  - publishPost()         │  - moderatePostAsync()               │
│  - getPostDetail()       │  - moderatePost()                    │
│  - updatePost()          │  - manualApprove()                   │
│  - deletePost()          │  - manualBlock()                     │
└──────────────┬───────────┴──────────────┬───────────────────────┘
               │                          │
               │                          ▼
               │           ┌──────────────────────────────┐
               │           │   CacheAsyncHelper           │
               │           │   - delayExecute()           │
               │           │   (异步执行审核)              │
               │           └──────────────┬───────────────┘
               │                          │
               │                          ▼
               │           ┌──────────────────────────────┐
               │           │   TencentCloudClient         │
               │           │   - moderatePost()           │
               │           │   - moderateText()           │
               │           │   (调用腾讯云审核API)         │
               │           └──────────────┬───────────────┘
               │                          │
               │                          ▼
               │           ┌──────────────────────────────┐
               │           │   PostStateMachine           │
               │           │   - transition()             │
               │           │   - canTransition()          │
               │           │   (状态转换核心逻辑)          │
               │           └──────────────┬───────────────┘
               │                          │
               │                          ▼
               │           ┌──────────────────────────────┐
               │           │   PostStateMachineListener   │
               │           │   - beforeTransition()       │
               │           │   - afterTransition()        │
               │           │   - onTransitionFailed()     │
               │           │   (状态转换监听器)            │
               │           └──────────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────────────────────────────┐
│                      数据访问层 (DAO Layer)                      │
├─────────────────────────────────────────────────────────────────┤
│  PostDao                                                         │
│  - save()                                                        │
│  - getById()                                                     │
│  - updateById()                                                  │
└──────────────┬──────────────────────────────────────────────────┘
               │
               ▼
┌─────────────────────────────────────────────────────────────────┐
│                       数据库 (Database)                          │
├─────────────────────────────────────────────────────────────────┤
│  tb_post (帖子表)                                                │
│  - id, user_id, content, status, ...                            │
└─────────────────────────────────────────────────────────────────┘
```

## 🔄 帖子发布与审核流程

```
用户发布帖子
    │
    ▼
┌─────────────────────────────────────┐
│ 1. PostController.publishPost()     │
│    接收用户请求                      │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 2. PostService.publishPost()        │
│    - 构建帖子实体                    │
│    - 设置状态为 REVIEWING           │
│    - 保存到数据库                    │
│    - 添加到布隆过滤器                │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 3. PostModerationService            │
│    .moderatePostAsync()             │
│    触发异步审核                      │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 4. CacheAsyncHelper                 │
│    .delayExecute()                  │
│    延迟100ms后执行                   │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 5. TencentCloudClient               │
│    .moderatePost()                  │
│    - 提取文本内容                    │
│    - 调用腾讯云审核API              │
│    - 返回审核结果事件                │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 6. PostModerationService            │
│    .triggerStateMachine()           │
│    触发状态机事件                    │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 7. PostStateMachineListener         │
│    .beforeTransition()              │
│    状态转换前回调                    │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 8. PostStateMachine                 │
│    .transition()                    │
│    执行状态转换                      │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 9. PostDao.updateById()             │
│    更新帖子状态到数据库              │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│ 10. PostStateMachineListener        │
│     .afterTransition()              │
│     状态转换成功回调                 │
│     - 发送通知                       │
│     - 更新缓存                       │
│     - 记录日志                       │
└─────────────────────────────────────┘
```

## 🎯 状态机核心设计

### 状态转换表

| 当前状态 | 触发事件 | 目标状态 | 说明 |
|---------|---------|---------|------|
| REVIEWING | APPROVE | NORMAL | 自动审核通过 |
| REVIEWING | BLOCK | BLOCKED | 自动审核屏蔽 |
| REVIEWING | MANUAL_REVIEW | REVIEWING | 需要人工复核 |
| NORMAL | BLOCK | BLOCKED | 后续发现违规 |
| NORMAL | MANUAL_BLOCK | BLOCKED | 人工屏蔽 |
| NORMAL | DELETE | DELETED | 删除帖子 |
| BLOCKED | MANUAL_APPROVE | NORMAL | 人工审核通过 |
| BLOCKED | DELETE | DELETED | 删除帖子 |
| DELETED | - | - | 终态，不可转换 |

### 状态机实现

```java
public class PostStateMachine {
    // 状态转换映射表
    private final Map<PostStatusEnum, Map<PostEventEnum, PostStatusEnum>> transitionMap;
    
    // 触发状态转换
    public TransitionResult transition(PostStatusEnum currentStatus, PostEventEnum event) {
        // 1. 验证状态和事件
        // 2. 查找转换规则
        // 3. 执行状态转换
        // 4. 返回转换结果
    }
}
```

## 🔐 安全性设计

### 1. 多层审核机制

- **第一层**: 自动审核（腾讯云内容安全）
- **第二层**: 人工复核（疑似违规内容）
- **第三层**: 用户举报（社区监督）

### 2. 异常处理

```java
try {
    // 执行审核
    PostEventEnum event = tencentCloudClient.moderatePost(postEntity);
    triggerStateMachine(postEntity.getId(), event);
} catch (Exception e) {
    // 审核失败时，触发人工复核，确保安全
    triggerStateMachine(postEntity.getId(), PostEventEnum.MANUAL_REVIEW);
}
```

### 3. 事务保证

```java
@Transactional(rollbackFor = Exception.class)
public void manualApprove(Long postId, Long operatorId, String reason) {
    // 状态转换和数据库更新在同一事务中
    triggerStateMachine(postId, PostEventEnum.MANUAL_APPROVE);
}
```

## ⚡ 性能优化

### 1. 异步审核

- 使用独立线程池 `cacheAsyncExecutor`
- 不阻塞主业务流程
- 延迟执行，避免瞬时压力

### 2. 线程池配置

```java
@Bean(name = "cacheAsyncExecutor")
public Executor cacheAsyncExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(Math.max(2, processors / 2));
    executor.setMaxPoolSize(processors);
    executor.setQueueCapacity(2000);
    executor.setThreadNamePrefix("cache-async-");
    return executor;
}
```

### 3. 批量处理

- 支持批量审核（未来扩展）
- 支持定时任务重试失败的审核

## 📊 监控指标

### 关键指标

1. **审核耗时**: 从发布到审核完成的时间
2. **审核通过率**: 自动审核通过的比例
3. **人工复核率**: 需要人工介入的比例
4. **违规率**: 被屏蔽的帖子比例

### 日志监控

```log
# 审核耗时
INFO - 帖子审核完成：帖子ID=123，耗时=150ms

# 状态转换
INFO - 状态转换成功：审核中 -> 正常

# 人工复核
WARN - 帖子需要人工复核：帖子ID=123

# 违规内容
WARN - 帖子内容违规：帖子ID=123，标签=色情
```

## 🔧 扩展性设计

### 1. 新增状态

```java
// 1. 在 PostStatusEnum 中添加
PENDING_APPEAL(4, "申诉中");

// 2. 在状态机中配置转换规则
Map<PostEventEnum, PostStatusEnum> blockedTransitions = new HashMap<>();
blockedTransitions.put(PostEventEnum.APPEAL, PostStatusEnum.PENDING_APPEAL);
```

### 2. 新增事件

```java
// 1. 在 PostEventEnum 中添加
APPEAL("APPEAL", "用户申诉");

// 2. 在状态机中配置转换规则
// 3. 在监听器中添加回调处理
```

### 3. 新增审核类型

```java
// 在 TencentCloudClient 中实现
public PostEventEnum moderateImage(String imageUrl) {
    // 调用腾讯云图片审核接口
}

public PostEventEnum moderateVideo(String videoUrl) {
    // 调用腾讯云视频审核接口
}
```

## 🧪 测试策略

### 单元测试

- 状态机转换逻辑测试
- 审核服务测试
- 监听器回调测试

### 集成测试

- 完整的发布-审核流程测试
- 人工审核流程测试
- 异常场景测试

### 压力测试

- 并发发布测试
- 审核性能测试
- 线程池压力测试

## 📝 最佳实践

1. **状态机设计**: 保持状态转换规则清晰，避免循环转换
2. **异步处理**: 耗时操作异步执行，不阻塞主流程
3. **异常处理**: 审核失败时触发人工复核，确保安全
4. **日志记录**: 记录关键操作，便于问题排查
5. **监控告警**: 监控审核指标，及时发现异常

## 🔗 相关文档

- [使用说明](README_STATE_MACHINE.md)
- [API文档](http://localhost:8080/swagger-ui.html)
- [腾讯云内容安全文档](https://cloud.tencent.com/document/product/1124)

---

**版本**: 1.0.0  
**更新时间**: 2025-12-20  
**作者**: SmartAlumniRecord Team

