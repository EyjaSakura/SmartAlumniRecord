# 腾讯云内容安全 API 使用说明

## 一、概述

腾讯云内容安全服务提供文本内容安全检测和AI生成识别功能，可识别文本中的色情、违法、谩骂、广告等风险内容。

### 功能特性

- **内容安全检测**：识别文本中的违规内容，返回处置建议和风险标签
- **AI生成识别**：判断文本是否为AI工具生成
- **多语言支持**：支持中文和英文
- **高性能**：默认1000次/秒的请求频率

## 二、配置

### 2.1 获取腾讯云密钥

1. 登录 [腾讯云控制台](https://console.cloud.tencent.com/)
2. 访问 [API密钥页面](https://console.cloud.tencent.com/cam/capi)
3. 点击「新建密钥」创建 SecretId/SecretKey
4. 保存密钥信息（每个账号最多2对密钥）

### 2.2 获取策略编号（BizType）

1. 登录 [内容安全控制台](https://console.cloud.tencent.com/cms/text/strategy)
2. 点击「新建策略」或使用默认策略（TencentCloudDefault）
3. 复制策略编号

### 2.3 配置 Nacos

在 Nacos 的 `retrofit-config.yaml` 中添加配置：

```yaml
# BaseUrl 配置
baseurl:
  tencent:
    cloud: https://tms.tencentcloudapi.com
    map: https://apis.map.qq.com

# 腾讯云配置
tencent:
  cloud:
    # 认证信息（必填）
    secret-id: YOUR_SECRET_ID
    secret-key: YOUR_SECRET_KEY
    # 地域（可选，默认：ap-guangzhou）
    region: ap-guangzhou
    # 文本内容安全配置
    tms:
      biz-type: TencentCloudDefault

# 腾讯地图配置
map:
  tencent:
    key: YOUR_TENCENT_MAP_API_KEY
```

**安全建议：** 使用 Nacos 的加密功能加密 `secret-key`。

## 三、快速开始

### 3.1 注入客户端

```java
@Service
public class ContentService {

    @Resource
    private TencentCloudClient tencentCloudClient;
    
    // 使用方法见下文
}
```

### 3.2 文本安全检测（简化版）

```java
/**
 * 检测文本是否安全
 */
public boolean checkTextSafe(String content) {
    return tencentCloudClient.isTextSafe(content);
}

/**
 * 获取文本风险标签
 */
public String getRiskLabel(String content) {
    String label = tencentCloudClient.getTextRiskLabel(content);
    // Normal-正常，Porn-色情，Abuse-谩骂，Ad-广告等
    return label;
}
```

### 3.3 文本安全检测（完整版）

```java
/**
 * 完整的文本安全检测
 */
public TextModerationResponse moderateText(String content, String dataId) {
    TextModerationResponse response = tencentCloudClient.textModeration(content, dataId);
    
    // 获取处置建议
    String suggestion = response.getSuggestion();  // Pass/Review/Block
    
    // 获取风险标签
    String label = response.getLabel();  // Normal/Porn/Abuse/Ad等
    
    // 获取置信度
    Integer score = response.getScore();  // 0-100
    
    // 获取命中关键词
    List<String> keywords = response.getKeywords();
    
    return response;
}
```

### 3.4 AI生成识别

```java
/**
 * 检测文本是否为AI生成
 */
public boolean isAIGenerated(String content) {
    TextModerationResponse response = tencentCloudClient.detectAIGenerated(content);
    // 根据 score 判断，score 越高表示是 AI 生成的概率越大
    return response.getScore() > 50;  // 阈值可根据实际情况调整
}
```

## 四、完整API说明

### 4.1 文本安全检测方法

**简化版：**

```java
// 方法1：只检测是否安全
boolean isSafe = tencentCloudClient.isTextSafe(content);

// 方法2：获取风险标签
String label = tencentCloudClient.getTextRiskLabel(content);

// 方法3：检测并返回完整响应
TextModerationResponse response = tencentCloudClient.textModeration(content);

// 方法4：检测并指定数据ID
TextModerationResponse response = tencentCloudClient.textModeration(content, dataId);
```

**完整版：**

```java
// 构建完整请求
TextModerationRequest request = TextModerationRequest.builder()
        .content(base64Content)  // Base64编码的文本
        .bizType("TencentCloudDefault")
        .dataId("post-12345")
        .sourceLanguage("zh")
        .type("TEXT")
        .user(TextModerationRequest.UserInfo.builder()
                .userId("user123")
                .nickname("张三")
                .accountType(1)
                .build())
        .build();

TextModerationResponse response = tencentCloudClient.textModeration(request);
```

### 4.2 AI生成识别方法

```java
// AI生成识别
TextModerationResponse response = tencentCloudClient.detectAIGenerated(content);

// 根据置信度判断
if (response.getScore() > 80) {
    // 高概率是AI生成
} else if (response.getScore() > 50) {
    // 中等概率是AI生成
} else {
    // 低概率是AI生成，可能是人工撰写
}
```

## 五、实战示例

### 5.1 帖子发布前的内容检测

```java
@Service
public class PostService {

    @Resource
    private TencentCloudClient tencentCloudClient;

    /**
     * 发布帖子前检测内容
     */
    public void createPost(PostCreateRequest request) {
        // 检测标题
        if (!tencentCloudClient.isTextSafe(request.getTitle())) {
            throw new BusinessException("标题包含违规内容");
        }
        
        // 检测正文
        TextModerationResponse response = tencentCloudClient.textModeration(
                request.getContent(), 
                "post-" + System.currentTimeMillis()
        );
        
        if (response.isBlock()) {
            // 直接拦截
            throw new BusinessException("内容包含违规信息：" + response.getLabel());
        } else if (response.isReview()) {
            // 需要人工审核
            log.warn("内容需要人工审核：label={}, keywords={}", 
                    response.getLabel(), response.getKeywords());
            // 保存到待审核队列
            saveForReview(request, response);
        } else {
            // 通过检测，正常发布
            savePost(request);
        }
    }
}
```

### 5.2 评论内容实时检测

```java
@Service
public class CommentService {

    @Resource
    private TencentCloudClient tencentCloudClient;

    /**
     * 发布评论
     */
    public void createComment(CommentCreateRequest request) {
        // 实时检测评论内容
        TextModerationResponse response = tencentCloudClient.textModeration(
                request.getContent(),
                "comment-" + request.getPostId()
        );
        
        // 根据建议处理
        switch (response.getSuggestion()) {
            case "Pass":
                // 通过，直接发布
                saveComment(request);
                break;
            case "Review":
                // 人工审核，先保存为待审核状态
                saveCommentForReview(request);
                break;
            case "Block":
                // 拦截
                throw new BusinessException("评论包含违规内容：" + response.getLabel());
        }
    }
}
```

### 5.3 批量检测历史数据

```java
@Service
public class ContentAuditService {

    @Resource
    private TencentCloudClient tencentCloudClient;

    /**
     * 批量检测历史帖子
     */
    public void auditHistoryPosts(List<Post> posts) {
        for (Post post : posts) {
            try {
                TextModerationResponse response = tencentCloudClient.textModeration(
                        post.getContent(),
                        "audit-" + post.getId()
                );
                
                if (!response.isPass()) {
                    log.warn("发现违规帖子：postId={}, label={}, score={}", 
                            post.getId(), response.getLabel(), response.getScore());
                    
                    // 标记为违规
                    markAsViolation(post.getId(), response);
                }
                
                // 避免频率限制
                Thread.sleep(10);  // 1000次/秒，间隔10ms
                
            } catch (Exception e) {
                log.error("检测失败：postId={}", post.getId(), e);
            }
        }
    }
}
```

### 5.4 敏感词过滤

```java
@Service
public class SensitiveWordService {

    @Resource
    private TencentCloudClient tencentCloudClient;

    /**
     * 获取文本中的敏感词
     */
    public List<String> getSensitiveWords(String content) {
        TextModerationResponse response = tencentCloudClient.textModeration(content);
        
        // 返回命中的关键词
        return response.getKeywords();
    }
    
    /**
     * 替换敏感词为***
     */
    public String replaceSensitiveWords(String content) {
        TextModerationResponse response = tencentCloudClient.textModeration(content);
        
        if (response.isPass()) {
            return content;
        }
        
        // 获取命中的关键词
        List<String> keywords = response.getKeywords();
        if (keywords == null || keywords.isEmpty()) {
            return content;
        }
        
        // 替换敏感词
        String result = content;
        for (String keyword : keywords) {
            String replacement = "*".repeat(keyword.length());
            result = result.replace(keyword, replacement);
        }
        
        return result;
    }
}
```

## 六、响应结果说明

### 6.1 处置建议（Suggestion）

| 值 | 说明 | 建议操作 |
|---|------|---------|
| Pass | 未识别到风险 | 正常发布 |
| Review | 建议人工二次确认 | 保存到待审核队列 |
| Block | 建议直接违规处置 | 拦截不允许发布 |

### 6.2 风险标签（Label）

| 值 | 说明 |
|---|------|
| Normal | 正常内容 |
| Porn | 色情内容 |
| Abuse | 谩骂内容 |
| Ad | 广告内容 |
| Illegal | 违法内容 |
| Terror | 暴恐内容 |
| Polity | 涉政内容 |

### 6.3 置信度（Score）

- 取值范围：0-100
- 值越高代表置信度越高
- 建议阈值：
  - Score >= 80：高风险，建议直接拦截
  - Score >= 50：中等风险，建议人工审核
  - Score < 50：低风险，可正常发布

## 七、最佳实践

### 7.1 异步检测

对于非实时场景，可以使用异步检测：

```java
@Service
public class AsyncContentService {

    @Resource
    private TencentCloudClient tencentCloudClient;
    
    @Async
    public CompletableFuture<TextModerationResponse> moderateTextAsync(String content) {
        return CompletableFuture.supplyAsync(() -> 
                tencentCloudClient.textModeration(content));
    }
}
```

### 7.2 结果缓存

对于相同内容，可以缓存检测结果：

```java
@Service
public class CachedContentService {

    @Resource
    private TencentCloudClient tencentCloudClient;
    
    @Cacheable(value = "text:moderation", key = "#content", unless = "#result == null")
    public TextModerationResponse moderateTextCached(String content) {
        return tencentCloudClient.textModeration(content);
    }
}
```

### 7.3 频率限制控制

```java
@Service
public class RateLimitedContentService {

    @Resource
    private TencentCloudClient tencentCloudClient;
    
    // 使用 Guava RateLimiter 限流
    private final RateLimiter rateLimiter = RateLimiter.create(900.0);  // 900次/秒
    
    public TextModerationResponse moderateTextWithLimit(String content) {
        // 获取令牌
        if (!rateLimiter.tryAcquire(1, TimeUnit.SECONDS)) {
            throw new BusinessException("请求频率过高，请稍后重试");
        }
        
        return tencentCloudClient.textModeration(content);
    }
}
```

### 7.4 错误处理

```java
@Service
public class SafeContentService {

    @Resource
    private TencentCloudClient tencentCloudClient;

    public boolean checkContent(String content) {
        try {
            return tencentCloudClient.isTextSafe(content);
        } catch (BusinessException e) {
            log.error("内容检测失败：{}", e.getMessage());
            
            // 根据错误码处理
            if ("RequestLimitExceeded".equals(e.getCode())) {
                // 频率限制，延迟重试
                Thread.sleep(1000);
                return checkContent(content);
            } else if ("UnauthorizedOperation.Unauthorized".equals(e.getCode())) {
                // 未开通权限或账号欠费
                throw new BusinessException("内容安全服务未开通或已欠费");
            }
            
            // 其他错误，为安全起见返回 false
            return false;
        }
    }
}
```

## 八、常见问题

### Q1: 如何处理Base64编码？

**自动编码：** 使用简化版方法会自动进行Base64编码

```java
// 自动编码（推荐）
TextModerationResponse response = tencentCloudClient.textModeration("待检测文本");
```

**手动编码：** 使用完整版方法需要手动编码

```java
// 手动编码
String content = "待检测文本";
String base64Content = Base64.getEncoder()
        .encodeToString(content.getBytes(StandardCharsets.UTF_8));

TextModerationRequest request = TextModerationRequest.builder()
        .content(base64Content)
        .build();
```

### Q2: 如何控制检测频率？

**默认频率：** 1000次/秒

**控制方法：**
1. 使用 RateLimiter 限流
2. 在应用层实现队列机制
3. 联系腾讯云客服提升配额

### Q3: 如何处理检测失败？

```java
try {
    TextModerationResponse response = tencentCloudClient.textModeration(content);
    // 处理结果
} catch (BusinessException e) {
    log.error("检测失败：code={}, message={}", e.getCode(), e.getMessage());
    
    // 根据错误码处理
    switch (e.getCode()) {
        case "RequestLimitExceeded":
            // 频率限制
            break;
        case "UnauthorizedOperation.Unauthorized":
            // 未开通权限
            break;
        case "InvalidParameter.ErrTextContentLen":
            // 文本过长
            break;
        default:
            // 其他错误
            break;
    }
}
```

### Q4: 如何开通服务？

1. 登录 [腾讯云控制台](https://console.cloud.tencent.com/)
2. 搜索「内容安全」或访问 [内容安全控制台](https://console.cloud.tencent.com/cms)
3. 点击「立即开通」
4. 选择套餐（有免费额度）
5. 完成开通

## 九、错误码说明

| 错误码 | 说明 | 解决方案 |
|-------|------|---------|
| InternalError.ErrTextTimeOut | 请求超时 | 重试请求 |
| InternalError.QueryReqLimited | 请求被限流 | 降低请求频率 |
| InvalidParameter.ErrTextContentLen | 文本长度过长 | 限制文本长度在10000字符内 |
| RequestLimitExceeded | 超过频率限制 | 等待后重试或提升配额 |
| UnauthorizedOperation.Unauthorized | 未开通权限/账号欠费 | 开通服务或充值 |

## 十、性能优化建议

### 10.1 批量检测

对于大量文本，使用批量检测可以提高效率：

```java
public void batchModerate(List<String> contents) {
    ExecutorService executor = Executors.newFixedThreadPool(10);
    
    for (String content : contents) {
        executor.submit(() -> {
            try {
                tencentCloudClient.textModeration(content);
            } catch (Exception e) {
                log.error("检测失败", e);
            }
        });
    }
    
    executor.shutdown();
}
```

### 10.2 结果缓存

```java
// 使用 Redis 缓存检测结果
@Cacheable(value = "text:moderation", key = "#content", ttl = 3600)
public TextModerationResponse moderateWithCache(String content) {
    return tencentCloudClient.textModeration(content);
}
```

### 10.3 预检测

在用户输入时进行预检测，提前提示：

```java
@RestController
public class ContentController {

    @Resource
    private TencentCloudClient tencentCloudClient;

    @PostMapping("/check")
    public CheckResult preCheck(@RequestBody String content) {
        TextModerationResponse response = tencentCloudClient.textModeration(content);
        
        return CheckResult.builder()
                .safe(response.isPass())
                .label(response.getLabel())
                .keywords(response.getKeywords())
                .build();
    }
}
```

## 十一、参考链接

- [腾讯云内容安全官网](https://cloud.tencent.com/product/tms)
- [API文档](https://cloud.tencent.com/document/product/1124)
- [控制台](https://console.cloud.tencent.com/cms)
- [API密钥管理](https://console.cloud.tencent.com/cam/capi)

---

**文档版本**: v1.0  
**更新日期**: 2025-12-18  
**维护者**: SZU Alumni Team

