# Framework Kafka

## 简介

提供 Kafka 通用配置和批量消费队列管理等基础能力。

## 功能特性

### 1. KafkaAutoConfiguration
- 自动配置 Kafka 监听容器
- 支持批量消费
- 支持手动提交 offset
- 可配置并发数

### 2. BatchConsumerQueueManager
- 内存队列缓冲
- 双重触发策略：
  - 队列大小达到阈值立即消费
  - 定时检查并消费
- 支持自定义批量消费回调
- 优雅关闭，确保消息不丢失

## 使用方式

### 引入依赖

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>framework-kafka</artifactId>
</dependency>
```

### 配置参数

```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: my-group
      # 其他配置...
```

### 使用批量消费队列管理器

```java
@Component
public class MyKafkaConsumer {
    
    private BatchConsumerQueueManager<MyMessage> queueManager;
    
    @PostConstruct
    public void init() {
        queueManager = new BatchConsumerQueueManager<>(
            10000,  // 队列容量
            500,    // 批量大小
            5,      // 定时间隔（秒）
            "MyConsumer"  // 消费者名称
        );
        queueManager.init();
        queueManager.setCallback(this::batchConsume);
    }
    
    @KafkaListener(topics = "my-topic")
    public void consume(List<MyMessage> messages, Acknowledgment ack) {
        queueManager.offerAll(messages);
        ack.acknowledge();
    }
    
    private void batchConsume(List<MyMessage> messages) {
        // 批量处理逻辑
    }
}
```

## 注意事项

1. 确保正确配置 Kafka 连接信息
2. 批量大小和定时间隔需根据业务场景调整
3. 消费失败的消息会重新入队，避免死循环

