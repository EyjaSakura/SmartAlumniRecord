# Component Kafka

## 简介

提供帖子相关的 Kafka 生产者和消费者服务，包括点赞和浏览功能的异步消息处理。

## 功能特性

### 1. PostKafkaProducer（生产者）
- 发送点赞消息（LIKE/UNLIKE）
- 发送浏览消息
- Redis 标记待同步消息
- 异步发送，失败自动清理标记

### 2. PostLikeKafkaConsumer（点赞消费者）
- 批量消费点赞消息
- 消息优化：抵消同一用户的点赞/取消操作
- 批量插入/删除点赞记录
- 从 Redis 同步点赞数到 MySQL

### 3. PostViewKafkaConsumer（浏览消费者）
- 批量消费浏览消息
- 按帖子聚合浏览量
- 从 Redis 同步浏览数到 MySQL

## 依赖关系

```
component-kafka
├── framework-kafka (Kafka 通用框架)
├── component-cache (缓存组件)
├── component-common (公共实体和DTO)
└── component-repository (数据访问层)
```

## 使用方式

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-kafka</artifactId>
</dependency>
```

### 2. 配置参数

```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: alumni-community
    producer:
      # 生产者配置...

post:
  kafka:
    topic:
      like: post-like-topic
      view: post-view-topic
  batch:
    queue-capacity: 10000
    batch-size: 500
    schedule-interval: 5
```

### 3. 发送消息

```java
@Service
public class PostService {
    
    @Autowired
    private PostKafkaProducer kafkaProducer;
    
    public void likePost(Long postId, Long userId) {
        // 业务逻辑...
        
        // 发送 Kafka 消息
        kafkaProducer.sendLikeMessage(postId, userId, PostActionEnum.LIKE);
    }
    
    public void viewPost(Long postId, Long userId) {
        // 业务逻辑...
        
        // 发送 Kafka 消息
        kafkaProducer.sendViewMessage(postId, userId);
    }
}
```

## 核心流程

### 点赞流程

```
用户点赞
  ↓
更新 Redis
  ↓
发送 Kafka 消息
  ↓
添加待同步标记
  ↓
消费者接收消息
  ↓
放入内存队列
  ↓
批量消费（达到阈值或定时触发）
  ↓
消息优化（抵消重复操作）
  ↓
批量更新 MySQL
  ↓
删除同步标记
```

### 浏览流程

```
用户浏览
  ↓
更新 Redis
  ↓
发送 Kafka 消息
  ↓
添加待同步标记
  ↓
消费者接收消息
  ↓
放入内存队列
  ↓
批量消费
  ↓
聚合浏览量
  ↓
批量更新 MySQL
  ↓
删除同步标记
```

## 消息优化策略

### 点赞消息优化

对于同一用户在同一批次中对同一帖子的多次点赞/取消操作，会进行智能抵消：

- **场景1**：LIKE → UNLIKE → LIKE → 最终状态：LIKE
- **场景2**：LIKE → UNLIKE → 最终状态：无操作（完全抵消）
- **场景3**：LIKE → LIKE → LIKE → 最终状态：LIKE（去重）

## 监控指标

系统会输出以下关键日志：

- 消息发送成功/失败
- 批量消费触发（队列大小或定时）
- 消息优化结果（原始数量、抵消数量）
- 数据库更新结果

## 注意事项

1. **消息顺序性**：按 postId 分区，保证同一帖子的消息有序
2. **幂等性**：消费失败会重试，确保业务逻辑幂等
3. **性能调优**：根据业务量调整批量大小和定时间隔
4. **监控告警**：关注 Kafka lag 和消费延迟

## 故障处理

### 消费失败
- 消息会重新入队
- 超过重试次数后记录错误日志
- 建议配置死信队列

### Redis 不可用
- 标记操作失败不影响 Kafka 消息发送
- 消费时会跳过 Redis 同步标记清理

### MySQL 不可用
- 事务回滚，消息重新入队
- 触发告警，需人工介入

