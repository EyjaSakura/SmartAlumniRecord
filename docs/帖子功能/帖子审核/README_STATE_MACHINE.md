# 帖子审核状态机系统使用说明

## 📋 概述

本系统实现了完整的帖子审核状态机，支持自动审核和人工复核，确保社区内容的安全性。

## 🎯 核心功能

### 1. 状态枚举（PostStatusEnum）

| 状态值 | 状态名称 | 说明 |
|--------|---------|------|
| 0 | DELETED | 已删除 |
| 1 | NORMAL | 正常（审核通过） |
| 2 | BLOCKED | 已屏蔽（违规内容） |
| 3 | REVIEWING | 审核中 |

### 2. 事件枚举（PostEventEnum）

| 事件代码 | 事件名称 | 说明 |
|---------|---------|------|
| SUBMIT | 提交审核 | 帖子发布时触发 |
| APPROVE | 审核通过 | 自动审核通过 |
| BLOCK | 审核屏蔽 | 自动审核发现违规 |
| MANUAL_REVIEW | 待人工复核 | 疑似违规，需人工判断 |
| MANUAL_APPROVE | 人工审核通过 | 管理员审核通过 |
| MANUAL_BLOCK | 人工审核屏蔽 | 管理员审核屏蔽 |
| DELETE | 删除 | 删除帖子 |

## 🔄 状态流转图

```
发布帖子
   ↓
REVIEWING（审核中）
   ├─ APPROVE事件 ───→ NORMAL（正常）
   ├─ BLOCK事件 ─────→ BLOCKED（已屏蔽）
   └─ MANUAL_REVIEW ─→ REVIEWING（等待人工复核）

NORMAL（正常）
   ├─ BLOCK事件 ─────→ BLOCKED（已屏蔽）
   └─ DELETE事件 ────→ DELETED（已删除）

BLOCKED（已屏蔽）
   ├─ MANUAL_APPROVE ─→ NORMAL（正常）
   └─ DELETE事件 ────→ DELETED（已删除）

DELETED（已删除）
   └─ 终态，不可再流转
```

## 🚀 使用流程

### 1. 发布帖子（自动触发审核）

```java
// 用户发布帖子
Long postId = postService.publishPost(request);

// 系统自动：
// 1. 保存帖子，状态设置为 REVIEWING
// 2. 触发异步审核
// 3. 调用腾讯云内容审核接口
// 4. 根据审核结果自动流转状态
```

### 2. 审核流程

#### 自动审核（异步）

```java
// PostModerationService 自动执行
postModerationService.moderatePostAsync(postEntity);

// 审核结果：
// - 通过：状态变更为 NORMAL
// - 屏蔽：状态变更为 BLOCKED
// - 疑似违规：保持 REVIEWING，等待人工复核
```

#### 人工复核

```java
// 管理员审核通过
postModerationService.manualApprove(postId, operatorId, "内容正常");

// 管理员审核屏蔽
postModerationService.manualBlock(postId, operatorId, "包含违规内容");
```

## 📦 核心组件

### 1. PostStateMachine（状态机）

负责状态转换的核心逻辑：

```java
@Resource
private PostStateMachine postStateMachine;

// 触发状态转换
TransitionResult result = postStateMachine.transition(currentStatus, event);

// 检查是否支持某个事件
boolean canTransition = postStateMachine.canTransition(currentStatus, event);

// 获取当前状态支持的所有事件
List<PostEventEnum> events = postStateMachine.getSupportedEvents(currentStatus);
```

### 2. PostStateMachineListener（监听器）

监听状态转换，执行业务逻辑：

- `beforeTransition()`: 状态转换前的回调
- `afterTransition()`: 状态转换成功后的回调
- `onTransitionFailed()`: 状态转换失败后的回调

### 3. PostModerationService（审核服务）

提供审核相关的业务接口：

```java
@Resource
private PostModerationService postModerationService;

// 异步审核（推荐）
postModerationService.moderatePostAsync(postEntity);

// 同步审核（测试用）
PostEventEnum event = postModerationService.moderatePost(postEntity);

// 人工审核通过
postModerationService.manualApprove(postId, operatorId, reason);

// 人工审核屏蔽
postModerationService.manualBlock(postId, operatorId, reason);
```

### 4. TencentCloudClient（腾讯云审核）

统一的内容审核入口：

```java
@Resource
private TencentCloudClient tencentCloudClient;

// 审核帖子（自动提取文本、标题、内容块）
PostEventEnum event = tencentCloudClient.moderatePost(postEntity);

// 返回值：
// - APPROVE: 审核通过
// - BLOCK: 内容违规
// - MANUAL_REVIEW: 疑似违规，需人工复核
```

## ⚙️ 配置说明

### 1. 异步执行器

使用 `CacheAsyncHelper` 进行异步审核，基于 `cacheAsyncExecutor` 线程池：

- **核心线程数**: CPU核心数 / 2（最小2）
- **最大线程数**: CPU核心数
- **队列容量**: 2000
- **线程名前缀**: `cache-async-`

### 2. 审核延迟

默认延迟 100ms 执行审核，避免对数据库造成瞬时压力：

```java
private static final long MODERATION_DELAY_MS = 100;
```

可在 `PostModerationServiceImpl` 中调整此参数。

## 🔍 审核规则

### 文本审核（已实现）

1. 提取帖子标题
2. 提取纯文本内容
3. 提取内容块中的文本
4. 拼接后调用腾讯云文本审核接口

### 图片审核（TODO）

```java
// TODO: 实现图片审核
// public PostEventEnum moderateImage(String imageUrl) {
//     // 调用腾讯云图片内容安全接口
// }
```

### 视频审核（TODO）

```java
// TODO: 实现视频审核
// public PostEventEnum moderateVideo(String videoUrl) {
//     // 调用腾讯云视频内容安全接口
// }
```

## 📊 监控与日志

### 日志级别

- **INFO**: 状态转换成功、审核完成
- **WARN**: 内容违规、需要人工复核
- **ERROR**: 状态转换失败、审核异常

### 关键日志示例

```log
# 帖子发布
INFO  - 帖子发布成功：postId=123，进入审核状态

# 审核完成
INFO  - 帖子审核完成：帖子ID=123，审核结果事件=审核通过

# 状态转换
INFO  - 状态转换成功：审核中 --[审核通过]--> 正常

# 违规内容
WARN  - 帖子内容违规，帖子ID=123，标签=色情

# 人工复核
WARN  - 帖子需要人工复核：帖子ID=123
```

## 🎨 扩展点

### 1. 自定义监听器逻辑

在 `PostStateMachineListener` 中扩展：

```java
private void onPostApproved(PostEntity postEntity, PostEventEnum event) {
    // TODO: 发送通知给用户
    // TODO: 更新缓存
    // TODO: 推送到推荐系统
}

private void onPostBlocked(PostEntity postEntity, PostEventEnum event) {
    // TODO: 发送通知给用户
    // TODO: 记录违规日志
    // TODO: 更新用户信用评分
}
```

### 2. 添加新的状态

1. 在 `PostStatusEnum` 中添加新状态
2. 在 `PostStateMachine.initTransitions()` 中配置转换规则
3. 在 `PostStateMachineListener` 中添加对应的回调处理

### 3. 添加新的事件

1. 在 `PostEventEnum` 中添加新事件
2. 在 `PostStateMachine.initTransitions()` 中配置转换规则
3. 在需要的地方触发事件

## ⚠️ 注意事项

1. **异步审核**: 审核是异步的，帖子发布后立即返回，审核结果稍后更新
2. **状态一致性**: 状态转换使用事务保证数据一致性
3. **异常处理**: 审核异常时会自动触发人工复核，确保安全
4. **性能优化**: 使用独立线程池，不影响主业务性能
5. **扩展性**: 状态机设计支持灵活扩展新的状态和事件

## 🧪 测试建议

### 单元测试

```java
@Test
void testStateMachine() {
    // 测试状态转换
    TransitionResult result = postStateMachine.transition(
        PostStatusEnum.REVIEWING, 
        PostEventEnum.APPROVE
    );
    assertTrue(result.isSuccess());
    assertEquals(PostStatusEnum.NORMAL, result.getTargetStatus());
}
```

### 集成测试

```java
@Test
void testPostModeration() {
    // 发布帖子
    Long postId = postService.publishPost(request);
    
    // 等待异步审核完成
    Thread.sleep(1000);
    
    // 验证状态
    PostEntity post = postDao.getById(postId);
    assertTrue(post.getStatus() == PostStatusEnum.NORMAL 
            || post.getStatus() == PostStatusEnum.BLOCKED
            || post.getStatus() == PostStatusEnum.REVIEWING);
}
```

## 📞 联系方式

如有问题，请联系开发团队。

---

**版本**: 1.0.0  
**更新时间**: 2025-12-20  
**作者**: SmartAlumniRecord Team

