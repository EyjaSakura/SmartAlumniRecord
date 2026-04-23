# Component-WX 微信小程序组件

## 📁 模块概述

`component-wx` 提供微信小程序的基础 API 调用能力和业务封装，包含：

1. **基础 API 层（WxService）**：纯粹的微信 API 调用
2. **业务封装层（WxContentSecurityService）**：面向业务场景的封装
3. **控制器层（WxSecurityController）**：RESTful API 接口

## 🏗️ 架构设计

```
component-wx/
├── config/
│   └── WxAutoConfiguration.java      # 自动配置
├── properties/
│   └── WxProperties.java             # 微信配置属性
├── service/
│   ├── WxService.java                # 基础 API 服务
│   └── WxContentSecurityService.java # 业务服务
├── controller/
│   └── WxSecurityController.java     # RESTful 接口
└── model/
    ├── 微信 API 模型（Wx 开头）
    │   ├── WxJscode2SessionResult.java
    │   ├── WxMsgSecCheckRequest.java
    │   ├── WxMsgSecCheckResponse.java
    │   ├── WxMediaCheckAsyncRequest.java
    │   ├── WxMediaCheckAsyncResponse.java
    │   ├── WxMediaCheckPushResult.java
    │   ├── WxMediaCheckResult.java
    │   └── WxMediaCheckDetail.java
    └── 业务模型
        ├── ContentSecurityResult.java
        ├── TextSecurityRequest.java
        ├── MediaSecurityRequest.java
        ├── SecurityScene.java
        └── MediaType.java
```

## 📦 依赖配置

```xml
<dependency>
    <groupId>com.szu.alumni</groupId>
    <artifactId>component-wx</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## 🚀 快速开始

### 1. 配置微信参数

在 `application.yml` 中配置：

```yaml
wx:
  miniapp:
    appid: ${WX_MINIAPP_APPID}
    secret: ${WX_MINIAPP_SECRET}
```

### 2. 使用业务服务（推荐）

```java
@Autowired
private WxContentSecurityService wxContentSecurityService;

// 文本内容检测
public void checkPostContent(String content, Long userId) {
    TextSecurityRequest request = new TextSecurityRequest();
    request.setContent(content);
    request.setScene(SecurityScene.FORUM);
    request.setUserId(userId);
    
    ContentSecurityResult result = wxContentSecurityService.checkTextSecurity(request);
    
    if (result.getStatus() == ContentSecurityResult.SecurityStatus.RISKY) {
        throw new BusinessException("内容包含违规信息");
    }
}

// 多媒体内容检测
public String checkImage(String imageUrl, Long userId) {
    MediaSecurityRequest request = new MediaSecurityRequest();
    request.setMediaUrl(imageUrl);
    request.setMediaType(MediaType.IMAGE);
    request.setScene(SecurityScene.PROFILE);
    request.setUserId(userId);
    
    return wxContentSecurityService.checkMediaSecurityAsync(request);
}
```

### 3. 使用基础 API（高级用法）

```java
@Autowired
private WxService wxService;

// 微信登录
public void login(String code) {
    WxJscode2SessionResult result = wxService.jsCode2Session(code);
    String openid = result.getOpenid();
}

// 文本检测
public void checkText(String content, String openid) {
    Integer result = wxService.checkTextSecurity(content, 2, openid);
    // result: 0=违规，1=正常，2=疑似违规
}
```

## 📋 功能说明

### 基础 API 服务（WxService）

| 方法 | 说明 | 返回类型 |
|------|------|---------|
| `jsCode2Session(code)` | 微信登录凭证校验 | `WxJscode2SessionResult` |
| `checkTextSecurity(content, scene, openid)` | 文本内容安全检测 | `Integer` |
| `checkMediaSecurityAsync(mediaUrl, mediaType, scene, openid)` | 多媒体异步检测 | `String` (trace_id) |
| `processMediaCheckPush(pushResult)` | 处理推送结果 | `String` (PASS/REJECT/REVIEW) |
| `getLabelDescription(label)` | 获取标签说明 | `String` |

### 业务服务（WxContentSecurityService）

| 方法 | 说明 | 返回类型 |
|------|------|---------|
| `checkTextSecurity(request)` | 文本检测（业务方法） | `ContentSecurityResult` |
| `checkTextSecurity(content, scene, openid)` | 文本检测（简化版） | `ContentSecurityResult` |
| `checkMediaSecurityAsync(request)` | 多媒体检测（业务方法） | `String` (trace_id) |
| `processMediaCheckPush(pushResult)` | 处理推送（业务方法） | `ContentSecurityResult` |

### RESTful API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/wx/security/text` | POST | 文本内容安全检测 |
| `/api/wx/security/media` | POST | 多媒体内容安全检测 |
| `/api/wx/security/push` | POST | 接收微信推送结果 |

## 🎯 使用场景

### 场景 1：用户发表帖子

```java
@PostMapping("/posts")
public Result<Void> createPost(@RequestBody PostCreateRequest request,
                                @RequestHeader("X-User-Id") Long userId) {
    // 1. 文本内容检测
    TextSecurityRequest securityRequest = new TextSecurityRequest();
    securityRequest.setContent(request.getContent());
    securityRequest.setScene(SecurityScene.FORUM);
    securityRequest.setUserId(userId);
    
    ContentSecurityResult result = wxContentSecurityService.checkTextSecurity(securityRequest);
    
    if (result.getStatus() == ContentSecurityResult.SecurityStatus.RISKY) {
        return Result.fail("内容包含违规信息");
    }
    
    // 2. 如果有图片，检测图片
    if (request.getImageUrls() != null) {
        for (String imageUrl : request.getImageUrls()) {
            MediaSecurityRequest mediaRequest = new MediaSecurityRequest();
            mediaRequest.setMediaUrl(imageUrl);
            mediaRequest.setMediaType(MediaType.IMAGE);
            mediaRequest.setScene(SecurityScene.FORUM);
            mediaRequest.setUserId(userId);
            
            String traceId = wxContentSecurityService.checkMediaSecurityAsync(mediaRequest);
            // 保存图片检测任务
        }
    }
    
    // 3. 保存帖子
    postService.create(request);
    
    return Result.success();
}
```

### 场景 2：接收微信推送结果

```java
@PostMapping("/api/wx/security/push")
public String receiveMediaCheckPush(@RequestBody WxMediaCheckPushResult pushResult) {
    try {
        log.info("收到微信内容安全检测结果推送：traceId={}", pushResult.getTraceId());

        // 处理检测结果
        ContentSecurityResult result = wxContentSecurityService.processMediaCheckPush(pushResult);

        // 根据业务需求处理检测结果
        switch (result.getStatus()) {
            case SAFE:
                // 检测通过
                userService.updateCheckStatus(pushResult.getTraceId(), "PASS");
                break;
            case RISKY:
                // 检测违规
                userService.updateCheckStatus(pushResult.getTraceId(), "REJECT");
                break;
            case REVIEW:
                // 疑似违规，人工审核
                userService.updateCheckStatus(pushResult.getTraceId(), "REVIEW");
                break;
            case ERROR:
                // 检测失败
                log.error("检测失败：traceId={}", pushResult.getTraceId());
                break;
        }

        return "success";
    } catch (Exception e) {
        log.error("处理微信推送结果失败", e);
        return "error";
    }
}
```

## 📊 模型说明

### 业务模型

#### ContentSecurityResult（检测结果）

```java
@Data
public class ContentSecurityResult {
    private SecurityStatus status;      // 安全状态
    private String label;               // 违规标签
    private Integer probability;        // 置信度
    private String suggestion;          // 检测建议
}
```

#### SecurityStatus（安全状态枚举）

- `SAFE` - 安全，通过
- `RISKY` - 违规，拒绝
- `REVIEW` - 待审核
- `ERROR` - 检测失败

#### SecurityScene（场景枚举）

- `PROFILE(1, "资料")` - 用户昵称、签名、个人资料等
- `COMMENT(2, "评论")` - 评论场景
- `FORUM(3, "论坛")` - 帖子、动态等
- `SOCIAL(4, "社交日志")` - 社交日志

#### MediaType（媒体类型枚举）

- `AUDIO(1, "音频")` - 音频文件
- `IMAGE(2, "图片")` - 图片文件

## 🔗 官方文档

- [微信登录凭证校验](https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/user-login/code2Session.html)
- [文本内容安全检测](https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_msgSecCheck.html)
- [多媒体内容安全检测](https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html)

## 🚀 最佳实践

1. **文本检测**：优先使用同步检测，实时返回结果
2. **图片/音频检测**：使用异步检测，配合推送处理
3. **降级策略**：当微信服务不可用时，使用本地敏感词过滤
4. **缓存策略**：相同内容可以缓存检测结果，避免重复检测
5. **监控告警**：监控检测成功率、违规率等指标

## ⚠️ 注意事项

1. **access_token 缓存**：WxService 中的 access_token 获取方法需要自行实现缓存（建议使用 Redis）
2. **openid 获取**：需要通过 userId 获取 openid 时，需要自行实现用户服务
3. **推送配置**：需要在微信后台配置推送接收地址
