# Kafka 部署和使用指南

## 📁 文件位置

### 服务器部署文件

所有 Kafka 相关文件位于服务器：`~/kafka/`

```
~/kafka/
├── docker-compose.yml      # Docker Compose 配置文件
└── create-topics.sh        # Topic 创建脚本
```

### 项目文件

```
D:\Code\SZU\Platform\
├── docker/
│   └── kafka/
│       ├── docker-compose.yml       # 本地开发配置
│       ├── create-topics.sh         # Topic 创建脚本
│       ├── install-docker.sh        # Docker 安装脚本
│       ├── deploy.sh                # 一键部署脚本
│       └── list-topics.sh           # Topic 查看脚本
└── docs/
    └── 部署/
        └── Kafka部署和使用指南.md    # 本文档
```

---

## 🚀 服务信息

| 服务 | 端口 | 访问地址 | 说明 |
|------|------|---------|------|
| Kafka | 9092 | localhost:9092 | 外部访问端口 |
| Kafka | 9093 | localhost:9093 | 容器内部端口 |
| ZooKeeper | 2181 | localhost:2181 | 协调服务 |
| Kafka UI | 8081 | http://服务器IP:8081 | Web管理界面 |

### Topics 信息

| Topic 名称 | 分区数 | 副本数 | 保留时间 | 用途 |
|-----------|--------|--------|----------|------|
| post-like-topic | 6 | 1 | 7天 | 帖子点赞消息 |
| post-view-topic | 6 | 1 | 7天 | 帖子浏览消息 |

---

## 📝 常用命令

### 服务管理命令

```bash
# 进入 Kafka 目录
cd ~/kafka

# 启动服务
docker compose up -d

# 查看服务状态
docker compose ps

# 查看所有日志
docker compose logs -f

# 查看 Kafka 日志
docker compose logs -f kafka

# 查看 ZooKeeper 日志
docker compose logs -f zookeeper

# 重启所有服务
docker compose restart

# 重启单个服务
docker compose restart kafka

# 停止服务
docker compose down

# 停止并删除所有数据（谨慎使用）
docker compose down -v

# 查看资源使用情况
docker stats kafka zookeeper kafka-ui
```

---

### Topic 管理命令

```bash
# 查看所有 Topics
docker exec kafka kafka-topics --list --bootstrap-server localhost:9093

# 查看 Topic 详细信息
docker exec kafka kafka-topics --describe \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic

# 创建 Topic
docker exec kafka kafka-topics --create \
  --bootstrap-server localhost:9093 \
  --topic 新topic名称 \
  --partitions 6 \
  --replication-factor 1 \
  --if-not-exists

# 删除 Topic（谨慎使用）
docker exec kafka kafka-topics --delete \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic

# 增加分区数（只能增加不能减少）
docker exec kafka kafka-topics --alter \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic \
  --partitions 12

# 修改 Topic 配置（例如保留时间）
docker exec kafka kafka-configs --alter \
  --bootstrap-server localhost:9093 \
  --entity-type topics \
  --entity-name post-like-topic \
  --add-config retention.ms=604800000
```

---

### 消费者组管理命令

```bash
# 查看所有消费者组
docker exec kafka kafka-consumer-groups --list \
  --bootstrap-server localhost:9093

# 查看消费者组详情（重要：查看消费延迟）
docker exec kafka kafka-consumer-groups --describe \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group

# 重置消费者组 offset 到最早
docker exec kafka kafka-consumer-groups --reset-offsets \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group \
  --topic post-like-topic \
  --to-earliest \
  --execute

# 重置到最新
docker exec kafka kafka-consumer-groups --reset-offsets \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group \
  --topic post-like-topic \
  --to-latest \
  --execute

# 重置到指定时间点
docker exec kafka kafka-consumer-groups --reset-offsets \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group \
  --topic post-like-topic \
  --to-datetime 2025-12-01T10:00:00.000 \
  --execute

# 删除消费者组（需要先停止消费者）
docker exec kafka kafka-consumer-groups --delete \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group
```

---

### 消息查看和测试命令

```bash
# 查看 Topic 最新消息（实时消费，Ctrl+C 停止）
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic

# 从头查看所有消息
docker exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic \
  --from-beginning \
  --max-messages 100

# 查看最新 10 条消息
docker exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic \
  --max-messages 10

# 发送测试消息（交互模式）
docker exec -it kafka kafka-console-producer \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic
# 输入消息后按 Enter，Ctrl+C 退出

# 发送 JSON 格式测试消息（单条）
echo '{"postId":1,"userId":100,"action":"LIKE"}' | docker exec -i kafka kafka-console-producer \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic

# 查看消息并显示 Key
docker exec kafka kafka-console-consumer \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic \
  --from-beginning \
  --property print.key=true \
  --property key.separator=: \
  --max-messages 10
```

---

### 性能测试命令

```bash
# 生产者性能测试（10万条消息，每条1KB）
docker exec kafka kafka-producer-perf-test \
  --topic post-like-topic \
  --num-records 100000 \
  --record-size 1000 \
  --throughput 10000 \
  --producer-props bootstrap.servers=localhost:9093

# 消费者性能测试
docker exec kafka kafka-consumer-perf-test \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic \
  --messages 100000 \
  --threads 1

# 查看 Broker 信息
docker exec kafka kafka-broker-api-versions \
  --bootstrap-server localhost:9093
```

---

### Docker 容器管理命令

```bash
# 进入 Kafka 容器
docker exec -it kafka bash

# 进入 ZooKeeper 容器
docker exec -it zookeeper bash

# 查看容器详细信息
docker inspect kafka

# 查看容器资源使用
docker stats kafka

# 清理未使用的 Docker 资源
docker system prune -a

# 查看 Docker 磁盘使用
docker system df
```

---

## ⚙️ Java Spring Boot 配置

### application-community.yml 完整配置

```yaml
spring:
  kafka:
    # Kafka 服务器地址
    # 本地开发：localhost:9092
    # 服务器部署：改成服务器IP:9092
    bootstrap-servers: localhost:9092
    
    # ========== 生产者配置 ==========
    producer:
      # 应答级别: all(-1)等待所有副本确认
      acks: all
      # 重试次数
      retries: 3
      # 批量发送大小 (16KB)
      batch-size: 16384
      # 批量发送延迟 (10ms)
      linger-ms: 10
      # 缓冲区大小 (32MB)
      buffer-memory: 33554432
      # Key 序列化器
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      # Value 序列化器 (JSON)
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      # 自定义配置
      properties:
        # 消息压缩 (snappy性能最佳)
        compression.type: snappy
        # 幂等性保证 (防止重复)
        enable.idempotence: true
    
    # ========== 消费者配置 ==========
    consumer:
      # 消费者组 ID
      group-id: post-data-sync-group
      # 自动提交关闭 (手动控制)
      enable-auto-commit: false
      # 从最早的消息开始消费
      auto-offset-reset: earliest
      # 单次拉取最大记录数
      max-poll-records: 500
      # Key 反序列化器
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      # Value 反序列化器
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      # 反序列化信任的包
      properties:
        spring.json.trusted.packages: com.szu.alumni.component.common.dto.kafka
    
    # ========== 监听器配置 ==========
    listener:
      # 并发消费者数量
      concurrency: 3
      # 轮询超时时间
      poll-timeout: 3000
      # 批量消费模式
      type: batch
      # 手动确认模式
      ack-mode: manual

# ========== 自定义配置 ==========
post:
  kafka:
    # Topic 名称
    topic:
      like: post-like-topic
      view: post-view-topic
    # 分区数量
    partitions: 6
    # 副本因子
    replication-factor: 1
    # 消息保留时间 (7天)
    retention-ms: 604800000

  # 批量消费配置
  batch:
    # 内存队列容量
    queue-capacity: 10000
    # 批量大小
    batch-size: 500
    # 定时消费间隔 (秒)
    schedule-interval: 5
```

### Maven 依赖配置

在根 `pom.xml` 的 `<properties>` 中添加：

```xml
<properties>
    <!-- Kafka -->
    <spring-kafka.version>3.3.0</spring-kafka.version>
</properties>
```

在根 `pom.xml` 的 `<dependencyManagement>` 中添加：

```xml
<dependencyManagement>
    <dependencies>
        <!-- Spring Kafka -->
        <dependency>
            <groupId>org.springframework.kafka</groupId>
            <artifactId>spring-kafka</artifactId>
            <version>${spring-kafka.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

在应用模块 `application-community/pom.xml` 中添加：

```xml
<dependencies>
    <!-- Spring Kafka -->
    <dependency>
        <groupId>org.springframework.kafka</groupId>
        <artifactId>spring-kafka</artifactId>
    </dependency>
</dependencies>
```

---

## 🔧 快速操作脚本

### 一键启动 Kafka

创建文件：`~/kafka/start.sh`

```bash
#!/bin/bash
cd ~/kafka
docker compose up -d
sleep 5
docker compose ps
echo "✅ Kafka 启动完成！"
echo "访问 Kafka UI: http://$(hostname -I | awk '{print $1}'):8081"
```

使用：

```bash
chmod +x ~/kafka/start.sh
bash ~/kafka/start.sh
```

### 一键查看状态

创建文件：`~/kafka/status.sh`

```bash
#!/bin/bash
echo "========== 容器状态 =========="
docker compose ps

echo ""
echo "========== Topics 列表 =========="
docker exec kafka kafka-topics --list --bootstrap-server localhost:9093

echo ""
echo "========== 消费者组列表 =========="
docker exec kafka kafka-consumer-groups --list --bootstrap-server localhost:9093

echo ""
echo "========== 消费者组详情 =========="
docker exec kafka kafka-consumer-groups --describe \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group 2>/dev/null || echo "消费者组不存在"
```

使用：

```bash
chmod +x ~/kafka/status.sh
bash ~/kafka/status.sh
```

### 一键重启 Kafka

创建文件：`~/kafka/restart.sh`

```bash
#!/bin/bash
cd ~/kafka
echo "停止服务..."
docker compose down
sleep 2
echo "启动服务..."
docker compose up -d
sleep 5
docker compose ps
echo "✅ Kafka 重启完成！"
```

使用：

```bash
chmod +x ~/kafka/restart.sh
bash ~/kafka/restart.sh
```

---

## 📊 监控和故障排查

### 查看消费延迟

```bash
# 查看消费者组的消费延迟（重要）
docker exec kafka kafka-consumer-groups --describe \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group

# 输出说明：
# LAG: 表示消费延迟（未消费的消息数）
# CURRENT-OFFSET: 当前消费到的位置
# LOG-END-OFFSET: 最新消息的位置
```

### 常见问题排查

```bash
# 1. 检查 Kafka 是否正常运行
docker compose ps
# 所有服务应该是 Up 状态

# 2. 查看错误日志
docker compose logs kafka | grep -i error

# 3. 查看磁盘空间
df -h

# 4. 查看内存使用
free -h

# 5. 测试连接性
telnet localhost 9092

# 6. 查看 Kafka 配置
docker exec kafka cat /etc/kafka/server.properties
```

### 性能监控指标

```bash
# 查看 Topic 消息总数
docker exec kafka kafka-run-class kafka.tools.GetOffsetShell \
  --broker-list localhost:9093 \
  --topic post-like-topic \
  --time -1

# 查看每个分区的消息数
docker exec kafka kafka-log-dirs \
  --bootstrap-server localhost:9093 \
  --describe \
  --topic-list post-like-topic
```

---

## 🔐 安全最佳实践

### 生产环境建议

1. **修改默认端口**
2. **配置防火墙规则**
3. **启用 SSL/TLS 加密**
4. **配置认证授权（SASL）**
5. **限制网络访问**
6. **定期备份数据**

### 防火墙配置

```bash
# 开放 Kafka 端口（仅允许应用服务器访问）
sudo ufw allow from 应用服务器IP to any port 9092

# 开放 Kafka UI 端口（仅允许管理员 IP 访问）
sudo ufw allow from 管理员IP to any port 8081

# 查看防火墙状态
sudo ufw status
```

---

## 📦 备份和恢复

### 备份 Kafka 数据

```bash
# 备份 Docker 卷数据
docker run --rm \
  -v kafka_kafka-data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/kafka-backup-$(date +%Y%m%d).tar.gz /data

# 查看备份文件
ls -lh kafka-backup-*.tar.gz
```

### 恢复 Kafka 数据

```bash
# 停止服务
docker compose down

# 恢复数据
docker run --rm \
  -v kafka_kafka-data:/data \
  -v $(pwd):/backup \
  alpine sh -c "cd / && tar xzf /backup/kafka-backup-20251201.tar.gz"

# 启动服务
docker compose up -d
```

---

## 🔗 相关文档链接

- [Kafka 设计文档](../项目规划/规划一%20帖子功能/kafka设计.md)
- [Kafka 官方文档](https://kafka.apache.org/documentation/)
- [Spring Kafka 文档](https://spring.io/projects/spring-kafka)
- [Kafka UI GitHub](https://github.com/provectus/kafka-ui)

---

## 📞 常见问题 FAQ

### Q1: 如何修改 Kafka 端口？

修改 `docker-compose.yml` 中的 `ports` 配置，然后重启服务。

### Q2: 如何增加 Kafka 内存？

修改 `docker-compose.yml` 中的 `KAFKA_HEAP_OPTS`：

```yaml
KAFKA_HEAP_OPTS: "-Xmx2G -Xms2G"  # 改成 2G
```

### Q3: 如何清空 Topic 的所有消息？

```bash
# 方法1: 删除并重建 Topic
docker exec kafka kafka-topics --delete \
  --bootstrap-server localhost:9093 \
  --topic post-like-topic

bash create-topics.sh

# 方法2: 设置保留时间为 1 秒，等待清空后恢复
docker exec kafka kafka-configs --alter \
  --bootstrap-server localhost:9093 \
  --entity-type topics \
  --entity-name post-like-topic \
  --add-config retention.ms=1000

# 等待 1 分钟后恢复
sleep 60

docker exec kafka kafka-configs --alter \
  --bootstrap-server localhost:9093 \
  --entity-type topics \
  --entity-name post-like-topic \
  --delete-config retention.ms
```

### Q4: 消费者消费不到消息怎么办？

```bash
# 1. 检查消费者组状态
docker exec kafka kafka-consumer-groups --describe \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group

# 2. 重置 offset 到最早
docker exec kafka kafka-consumer-groups --reset-offsets \
  --bootstrap-server localhost:9093 \
  --group post-data-sync-group \
  --all-topics \
  --to-earliest \
  --execute

# 3. 重启应用
```

### Q5: 如何升级 Kafka 版本？

```bash
# 1. 修改 docker-compose.yml 中的镜像版本
# image: confluentinc/cp-kafka:7.5.0 改成新版本

# 2. 停止服务
docker compose down

# 3. 拉取新镜像
docker compose pull

# 4. 启动服务
docker compose up -d
```

---

**文档版本：** v1.0  
**创建日期：** 2025-12-01  
**最后更新：** 2025-12-01  
**维护团队：** SmartAlumniRecord 技术团队

---

## 快速命令索引

```bash
# 服务管理
docker compose up -d              # 启动
docker compose ps                 # 状态
docker compose logs -f kafka      # 日志
docker compose restart            # 重启
docker compose down               # 停止

# Topic 管理
bash create-topics.sh                                    # 创建 Topics
docker exec kafka kafka-topics --list ...                # 列表
docker exec kafka kafka-topics --describe ...            # 详情

# 消费者管理
docker exec kafka kafka-consumer-groups --list ...       # 列表
docker exec kafka kafka-consumer-groups --describe ...   # 详情

# 测试
echo '{"test":"data"}' | docker exec -i kafka kafka-console-producer ...  # 发送
docker exec kafka kafka-console-consumer ... --from-beginning             # 接收

# Kafka UI
http://服务器IP:8081
```

