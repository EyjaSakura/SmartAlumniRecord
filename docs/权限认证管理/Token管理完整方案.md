# Token管理完整方案

## 目录
1. [当前JWT固定有效期方案的缺点分析](#1-当前jwt固定有效期方案的缺点分析)
2. [Redis存储Token方案设计](#2-redis存储token方案设计)
3. [重复登录处理策略](#3-重复登录处理策略)
4. [单点登录（SSO）实现](#4-单点登录sso实现)
5. [多设备登录管理](#5-多设备登录管理)
6. [完整解决方案](#6-完整解决方案)
7. [技术实现细节](#7-技术实现细节)

---

## 1. 当前JWT固定有效期方案的缺点分析

### 1.1 安全性问题

#### ❌ 无法主动撤销Token
- **问题**：Token一旦签发，在7天内都有效，即使：
  - 用户修改了密码
  - 用户被管理员禁用
  - 检测到异常登录行为
  - Token泄露需要紧急撤销
- **影响**：存在严重的安全隐患，无法及时阻止非法访问

#### ❌ 无法实现强制下线
- **问题**：无法主动让用户下线，只能等待Token自然过期
- **场景**：
  - 管理员需要强制某个用户下线
  - 检测到账号异常，需要立即下线
  - 用户主动退出登录，但Token仍然有效

#### ❌ Token泄露风险
- **问题**：Token泄露后，攻击者可以在7天内持续使用
- **影响**：无法及时止损，安全风险窗口期过长

### 1.2 灵活性不足

#### ❌ 无法动态调整有效期
- **问题**：所有用户都是7天有效期，无法根据业务需求调整
- **需求场景**：
  - 普通用户7天，VIP用户30天
  - 移动端7天，Web端1天
  - 记住密码14天，不记住密码1天

#### ❌ 无法实现Token刷新机制
- **问题**：无法实现类似OAuth2的refresh token机制
- **影响**：用户体验差，需要频繁重新登录

### 1.3 管理能力缺失

#### ❌ 无法统计在线用户
- **问题**：无法知道当前有多少用户在线
- **影响**：无法进行用户行为分析、运营数据分析

#### ❌ 无法查看登录历史
- **问题**：无法记录用户的登录设备、登录时间、登录地点
- **影响**：无法进行安全审计、异常检测

#### ❌ 无法实现设备管理
- **问题**：无法限制用户登录设备数量
- **影响**：无法实现"最多3台设备同时在线"等需求

---

## 2. Redis存储Token方案设计

### 2.1 存储结构设计

#### 方案A：以Token为Key（当前方案）
```
Key: token:${token}
Value: UserContext对象（JSON）
TTL: 7天
```

**优点**：
- 验证Token时直接查询，性能好
- 实现简单

**缺点**：
- 无法根据userId查询所有Token
- 无法实现单点登录（无法删除同一用户的其他Token）

#### 方案B：以UserId为Key（推荐方案）
```
Key: user:token:${userId}
Value: Token字符串
TTL: 7天
```

**优点**：
- 可以根据userId快速查找Token
- 方便实现单点登录（删除旧Token）

**缺点**：
- 每次登录会覆盖旧Token
- 无法支持多设备登录

#### 方案C：混合存储（最佳方案）⭐

**主存储：以UserId为Key，存储Token信息**
```
Key: user:token:${userId}
Value: {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "deviceId": "device_123456",
    "deviceType": "WEB",
    "loginTime": 1704067200000,
    "lastAccessTime": 1704067200000,
    "ip": "192.168.1.100",
    "userAgent": "Mozilla/5.0..."
}
TTL: 7天
```

**反向索引：以Token为Key，存储UserId**
```
Key: token:user:${token}
Value: ${userId}
TTL: 7天
```

**设备列表：存储用户的所有设备Token**
```
Key: user:devices:${userId}
Type: Set
Members: ["device_123456", "device_789012"]
TTL: 7天
```

**设备详情：每个设备的详细信息**
```
Key: user:device:${userId}:${deviceId}
Value: {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "deviceType": "WEB",
    "deviceName": "Chrome浏览器",
    "loginTime": 1704067200000,
    "lastAccessTime": 1704067200000,
    "ip": "192.168.1.100"
}
TTL: 7天
```

### 2.2 方案对比

| 方案 | 单点登录 | 多设备登录 | 设备管理 | 性能 | 复杂度 |
|------|---------|-----------|---------|------|--------|
| 方案A | ❌ | ✅ | ❌ | ⭐⭐⭐⭐⭐ | ⭐ |
| 方案B | ✅ | ❌ | ❌ | ⭐⭐⭐⭐ | ⭐⭐ |
| 方案C | ✅ | ✅ | ✅ | ⭐⭐⭐⭐ | ⭐⭐⭐ |

**推荐使用方案C**，虽然复杂度稍高，但功能最完整，可以满足所有业务需求。

---

## 3. 重复登录处理策略

### 3.1 策略对比

#### 策略1：返回新Token，保留旧Token（多设备登录）
```
用户A在设备1登录 → Token1
用户A在设备2登录 → Token2（设备1的Token1仍然有效）
```

**优点**：
- 用户体验好，可以在多个设备同时使用
- 适合个人应用、社交应用

**缺点**：
- 安全性较低，Token泄露风险增加
- 无法控制设备数量

**适用场景**：
- 个人笔记应用
- 社交平台
- 内容阅读应用

#### 策略2：返回新Token，删除旧Token（单点登录）
```
用户A在设备1登录 → Token1
用户A在设备2登录 → Token2（设备1的Token1被删除，自动下线）
```

**优点**：
- 安全性高，同一时间只有一个有效Token
- 适合企业应用、金融应用

**缺点**：
- 用户体验差，多设备需要频繁登录
- 不适合多设备使用场景

**适用场景**：
- 企业管理系统
- 金融支付系统
- 高安全要求的应用

#### 策略3：返回新Token，限制设备数量（推荐）⭐
```
配置：最多允许3台设备同时在线

用户A在设备1登录 → Token1（设备数：1）
用户A在设备2登录 → Token2（设备数：2）
用户A在设备3登录 → Token3（设备数：3）
用户A在设备4登录 → Token4（删除最旧的Token1，设备数：3）
```

**优点**：
- 平衡了安全性和用户体验
- 可以灵活配置设备数量限制
- 可以查看和管理设备列表

**缺点**：
- 实现复杂度较高

**适用场景**：
- 大多数企业应用
- 电商平台
- 内容创作平台

### 3.2 推荐策略：限制设备数量

**实现逻辑**：
1. 用户登录时，生成新的Token和设备ID
2. 检查该用户当前在线设备数量
3. 如果设备数 < 最大限制：
   - 添加新设备
   - 返回新Token
4. 如果设备数 >= 最大限制：
   - 删除最旧的设备Token（按最后访问时间）
   - 添加新设备
   - 返回新Token
5. 记录设备信息（设备类型、IP、登录时间等）

---

## 4. 单点登录（SSO）实现

### 4.1 实现方案

**核心思路**：同一用户在同一时间只能有一个有效的Token

**实现步骤**：
1. 用户登录时，检查是否已有Token
2. 如果存在旧Token：
   - 删除旧Token（从Redis中删除）
   - 生成新Token
   - 存储新Token
3. 如果不存在旧Token：
   - 直接生成新Token
   - 存储新Token

**Redis操作**：
```java
// 1. 删除旧Token
redisClient.delete("user:token:" + userId);
redisClient.delete("token:user:" + oldToken);

// 2. 存储新Token
redisClient.set("user:token:" + userId, newToken, 7天);
redisClient.set("token:user:" + newToken, userId, 7天);
```

### 4.2 强制下线实现

**场景**：管理员需要强制某个用户下线

**实现**：
```java
public void forceLogout(Long userId) {
    // 1. 获取用户当前Token
    String token = redisClient.get("user:token:" + userId);
    
    // 2. 删除所有相关数据
    redisClient.delete("user:token:" + userId);
    redisClient.delete("token:user:" + token);
    
    // 3. 可选：记录下线日志
    log.info("用户被强制下线: userId={}", userId);
}
```

---

## 5. 多设备登录管理

### 5.1 设备识别

**设备ID生成策略**：
```java
// 方式1：基于设备指纹（推荐）
String deviceId = DigestUtil.md5Hex(
    userAgent + ip + screenResolution + timezone
);

// 方式2：基于UUID（简单）
String deviceId = "device_" + IdUtil.simpleUUID();

// 方式3：客户端传入设备ID
String deviceId = request.getHeader("X-Device-Id");
```

### 5.2 设备信息存储

**设备信息结构**：
```json
{
    "deviceId": "device_123456",
    "deviceType": "WEB|MOBILE|TABLET",
    "deviceName": "Chrome浏览器",
    "os": "Windows 10",
    "browser": "Chrome 120",
    "loginTime": 1704067200000,
    "lastAccessTime": 1704067200000,
    "ip": "192.168.1.100",
    "location": "广东省深圳市"
}
```

### 5.3 设备管理功能

#### 5.3.1 查看设备列表
```java
public List<DeviceInfo> getDeviceList(Long userId) {
    // 从Redis获取用户所有设备
    Set<String> deviceIds = redisClient.sget("user:devices:" + userId);
    
    List<DeviceInfo> devices = new ArrayList<>();
    for (String deviceId : deviceIds) {
        DeviceInfo device = redisClient.get("user:device:" + userId + ":" + deviceId);
        devices.add(device);
    }
    
    // 按最后访问时间排序
    devices.sort((a, b) -> Long.compare(b.getLastAccessTime(), a.getLastAccessTime()));
    
    return devices;
}
```

#### 5.3.2 踢出指定设备
```java
public void kickDevice(Long userId, String deviceId) {
    // 1. 获取设备Token
    DeviceInfo device = redisClient.get("user:device:" + userId + ":" + deviceId);
    String token = device.getToken();
    
    // 2. 删除Token相关数据
    redisClient.delete("user:token:" + userId + ":" + deviceId);
    redisClient.delete("token:user:" + token);
    
    // 3. 从设备列表中移除
    redisClient.srem("user:devices:" + userId, deviceId);
    
    // 4. 删除设备详情
    redisClient.delete("user:device:" + userId + ":" + deviceId);
}
```

#### 5.3.4 踢出其他所有设备（保留当前设备）
```java
public void kickOtherDevices(Long userId, String currentDeviceId) {
    // 1. 获取所有设备
    Set<String> deviceIds = redisClient.sget("user:devices:" + userId);
    
    // 2. 删除除当前设备外的所有设备
    for (String deviceId : deviceIds) {
        if (!deviceId.equals(currentDeviceId)) {
            kickDevice(userId, deviceId);
        }
    }
}
```

### 5.4 离开电脑A，在电脑B登录的处理

**场景**：用户在电脑A登录，Token未过期，现在想在电脑B登录

**处理方案**：

#### 方案1：允许登录，踢出旧设备（推荐）
```
1. 用户在电脑B登录
2. 系统检测到电脑A的Token仍然有效
3. 自动删除电脑A的Token
4. 生成电脑B的新Token
5. 返回新Token给电脑B
```

**优点**：
- 用户体验好，无需手动退出
- 安全性高，旧设备自动失效

**实现**：
```java
public LoginResponse login(String username, String password, String deviceId) {
    // 1. 验证用户身份
    UserEntity user = validateUser(username, password);
    
    // 2. 检查是否已有Token（单设备登录）
    String oldToken = redisClient.get("user:token:" + user.getId());
    if (oldToken != null) {
        // 删除旧Token
        redisClient.delete("user:token:" + user.getId());
        redisClient.delete("token:user:" + oldToken);
        log.info("用户重复登录，已删除旧Token: userId={}", user.getId());
    }
    
    // 3. 生成新Token
    String newToken = jwtUtil.generateToken(userContext);
    
    // 4. 存储新Token
    redisClient.set("user:token:" + user.getId(), newToken, 7天);
    redisClient.set("token:user:" + newToken, user.getId(), 7天);
    
    return LoginResponse.builder().token(newToken).build();
}
```

#### 方案2：允许登录，保留旧设备（多设备登录）
```
1. 用户在电脑B登录
2. 系统检查设备数量是否超限
3. 如果未超限：添加新设备，返回新Token
4. 如果超限：删除最旧的设备，添加新设备，返回新Token
```

**实现**：参考"限制设备数量"策略

---

## 6. 完整解决方案

### 6.1 方案概述

**核心设计**：
- ✅ Redis存储Token，支持主动撤销
- ✅ 支持单点登录和多设备登录（可配置）
- ✅ 完整的设备管理功能
- ✅ Token刷新机制
- ✅ 登录历史记录

### 6.2 Redis存储结构（最终方案）

#### 主Token存储（单设备登录模式）
```
Key: user:token:${userId}
Value: {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "deviceId": "device_123456",
    "deviceType": "WEB",
    "loginTime": 1704067200000,
    "lastAccessTime": 1704067200000,
    "ip": "192.168.1.100"
}
TTL: 7天
```

#### 反向索引
```
Key: token:user:${token}
Value: ${userId}
TTL: 7天
```

#### 多设备模式（可选）
```
Key: user:devices:${userId}
Type: Set
Members: ["device_123456", "device_789012"]
TTL: 7天

Key: user:device:${userId}:${deviceId}
Value: {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "deviceType": "WEB",
    "deviceName": "Chrome浏览器",
    "loginTime": 1704067200000,
    "lastAccessTime": 1704067200000,
    "ip": "192.168.1.100"
}
TTL: 7天
```

### 6.3 登录流程

```
1. 用户提交登录信息（username + password）
   ↓
2. 验证用户身份
   ↓
3. 检查登录模式配置
   ├─ 单点登录模式
   │   ├─ 删除旧Token（如果存在）
   │   └─ 生成新Token
   │
   └─ 多设备登录模式
       ├─ 检查设备数量限制
       ├─ 如果超限：删除最旧设备
       └─ 生成新Token
   ↓
4. 存储Token到Redis
   ├─ user:token:${userId} → Token信息
   └─ token:user:${token} → userId
   ↓
5. 记录设备信息（可选）
   ├─ user:device:${userId}:${deviceId} → 设备详情
   └─ user:devices:${userId} → 设备ID集合
   ↓
6. 返回Token给客户端
```

### 6.4 Token验证流程

```
1. 客户端请求携带Token
   ↓
2. 网关拦截器提取Token
   ↓
3. 验证Token格式和签名（JWT验证）
   ↓
4. 从Redis查询Token是否存在
   Key: token:user:${token}
   ↓
5. 如果Token不存在 → 返回401未授权
   ↓
6. 如果Token存在 → 获取userId
   ↓
7. 更新最后访问时间
   Key: user:token:${userId} → 更新lastAccessTime
   ↓
8. 从Token解析用户信息
   ↓
9. 将用户信息添加到请求头，传递给下游服务
```

### 6.5 退出登录流程

```
1. 客户端调用退出接口
   ↓
2. 从请求头提取Token
   ↓
3. 从Redis删除Token
   ├─ 删除 user:token:${userId}
   └─ 删除 token:user:${token}
   ↓
4. 删除设备信息（多设备模式）
   ├─ 删除 user:device:${userId}:${deviceId}
   └─ 从 user:devices:${userId} 中移除deviceId
   ↓
5. 返回成功
```

### 6.6 Token刷新流程

```
1. 客户端Token即将过期（如剩余1天）
   ↓
2. 客户端调用刷新接口，携带当前Token
   ↓
3. 验证当前Token是否有效
   ↓
4. 生成新Token（有效期重新计算）
   ↓
5. 更新Redis中的Token
   ├─ 删除旧Token索引
   ├─ 更新 user:token:${userId} 为新Token
   └─ 添加新Token索引 token:user:${newToken}
   ↓
6. 返回新Token给客户端
```

---

## 7. 技术实现细节

### 7.1 配置项设计

```yaml
jwt:
  secret: SmartAlumniRecordSecretKeyForJWT2024
  expiration: 604800000  # 7天（毫秒）
  header: Authorization
  token-prefix: "Bearer "
  
token:
  # 登录模式：SINGLE（单点登录）或 MULTI（多设备登录）
  login-mode: SINGLE
  # 最大设备数量（多设备模式）
  max-devices: 3
  # Token刷新阈值（剩余时间小于此值时可以刷新）
  refresh-threshold: 86400000  # 1天（毫秒）
  # 是否记录登录历史
  record-login-history: true
```

### 7.2 核心接口设计

```java
public interface TokenService {
    /**
     * 登录并生成Token
     */
    LoginResponse login(String username, String password, String deviceId);
    
    /**
     * 验证Token是否有效
     */
    boolean validateToken(String token);
    
    /**
     * 刷新Token
     */
    String refreshToken(String oldToken);
    
    /**
     * 退出登录
     */
    void logout(String token);
    
    /**
     * 强制下线
     */
    void forceLogout(Long userId);
    
    /**
     * 获取设备列表
     */
    List<DeviceInfo> getDeviceList(Long userId);
    
    /**
     * 踢出指定设备
     */
    void kickDevice(Long userId, String deviceId);
    
    /**
     * 踢出其他所有设备
     */
    void kickOtherDevices(Long userId, String currentDeviceId);
}
```

### 7.3 关键代码实现

#### 7.3.1 登录实现（单点登录模式）

```java
public LoginResponse login(String username, String password, String deviceId) {
    // 1. 验证用户身份
    UserEntity user = validateUser(username, password);
    
    // 2. 检查是否已有Token（单点登录）
    String oldTokenKey = "user:token:" + user.getId();
    TokenInfo oldTokenInfo = redisClient.get(oldTokenKey, TokenInfo.class);
    
    if (oldTokenInfo != null) {
        // 删除旧Token
        String oldToken = oldTokenInfo.getToken();
        redisClient.delete("token:user:" + oldToken);
        redisClient.delete(oldTokenKey);
        log.info("用户重复登录，已删除旧Token: userId={}, deviceId={}", 
                user.getId(), oldTokenInfo.getDeviceId());
    }
    
    // 3. 生成新Token
    UserContext userContext = buildUserContext(user);
    String newToken = jwtUtil.generateToken(userContext);
    
    // 4. 构建Token信息
    TokenInfo tokenInfo = TokenInfo.builder()
            .token(newToken)
            .deviceId(deviceId)
            .deviceType(detectDeviceType(request))
            .loginTime(System.currentTimeMillis())
            .lastAccessTime(System.currentTimeMillis())
            .ip(getClientIp(request))
            .build();
    
    // 5. 存储Token
    redisClient.set(oldTokenKey, tokenInfo, 7 * 24 * 60 * 60); // 7天
    redisClient.set("token:user:" + newToken, user.getId(), 7 * 24 * 60 * 60);
    
    // 6. 返回登录响应
    return LoginResponse.builder()
            .token(newToken)
            .userId(user.getId())
            .username(user.getUsername())
            .build();
}
```

#### 7.3.2 Token验证实现

```java
public boolean validateToken(String token) {
    try {
        // 1. JWT格式和签名验证
        if (!jwtUtil.validateToken(token)) {
            return false;
        }
        
        // 2. 从Redis查询Token是否存在
        Long userId = redisClient.get("token:user:" + token, Long.class);
        if (userId == null) {
            log.warn("Token不存在于Redis: token={}", token);
            return false;
        }
        
        // 3. 更新最后访问时间
        String tokenKey = "user:token:" + userId;
        TokenInfo tokenInfo = redisClient.get(tokenKey, TokenInfo.class);
        if (tokenInfo != null) {
            tokenInfo.setLastAccessTime(System.currentTimeMillis());
            redisClient.set(tokenKey, tokenInfo, 7 * 24 * 60 * 60);
        }
        
        return true;
    } catch (Exception e) {
        log.error("Token验证失败: token={}", token, e);
        return false;
    }
}
```

#### 7.3.3 多设备登录实现

```java
public LoginResponse loginMultiDevice(String username, String password, String deviceId) {
    // 1. 验证用户身份
    UserEntity user = validateUser(username, password);
    
    // 2. 获取当前设备列表
    String devicesKey = "user:devices:" + user.getId();
    Set<String> deviceIds = redisClient.sget(devicesKey);
    
    // 3. 检查设备数量限制
    int maxDevices = tokenProperties.getMaxDevices();
    if (deviceIds != null && deviceIds.size() >= maxDevices) {
        // 删除最旧的设备
        String oldestDeviceId = findOldestDevice(user.getId(), deviceIds);
        kickDevice(user.getId(), oldestDeviceId);
        log.info("设备数量超限，已删除最旧设备: userId={}, deviceId={}", 
                user.getId(), oldestDeviceId);
    }
    
    // 4. 生成新Token
    UserContext userContext = buildUserContext(user);
    String newToken = jwtUtil.generateToken(userContext);
    
    // 5. 存储设备信息
    DeviceInfo deviceInfo = DeviceInfo.builder()
            .token(newToken)
            .deviceId(deviceId)
            .deviceType(detectDeviceType(request))
            .deviceName(detectDeviceName(request))
            .loginTime(System.currentTimeMillis())
            .lastAccessTime(System.currentTimeMillis())
            .ip(getClientIp(request))
            .build();
    
    // 6. 存储到Redis
    String deviceKey = "user:device:" + user.getId() + ":" + deviceId;
    redisClient.set(deviceKey, deviceInfo, 7 * 24 * 60 * 60);
    redisClient.sset(devicesKey, deviceId, 7 * 24 * 60 * 60);
    redisClient.set("token:user:" + newToken, user.getId(), 7 * 24 * 60 * 60);
    
    return LoginResponse.builder().token(newToken).build();
}
```

### 7.4 缓存Key设计规范

```java
public class TokenCacheConstants {
    // 用户Token（单设备模式）
    public static String getUserTokenKey(Long userId) {
        return "user:token:" + userId;
    }
    
    // Token反向索引
    public static String getTokenUserKey(String token) {
        return "token:user:" + token;
    }
    
    // 用户设备列表（多设备模式）
    public static String getUserDevicesKey(Long userId) {
        return "user:devices:" + userId;
    }
    
    // 设备详情（多设备模式）
    public static String getDeviceKey(Long userId, String deviceId) {
        return "user:device:" + userId + ":" + deviceId;
    }
}
```

---

## 8. 总结

### 8.1 方案优势

1. **安全性高**
   - ✅ 支持Token主动撤销
   - ✅ 支持强制下线
   - ✅ 支持设备管理

2. **灵活性好**
   - ✅ 支持单点登录和多设备登录（可配置）
   - ✅ 支持设备数量限制
   - ✅ 支持Token刷新

3. **可管理性强**
   - ✅ 可以查看在线用户
   - ✅ 可以查看设备列表
   - ✅ 可以踢出指定设备

4. **用户体验好**
   - ✅ 自动处理重复登录
   - ✅ 支持多设备使用（可选）
   - ✅ Token自动刷新

### 8.2 推荐配置

**企业应用（高安全性要求）**：
```yaml
token:
  login-mode: SINGLE  # 单点登录
  max-devices: 1
  record-login-history: true
```

**个人应用（用户体验优先）**：
```yaml
token:
  login-mode: MULTI  # 多设备登录
  max-devices: 5
  record-login-history: false
```

**平衡方案（推荐）**：
```yaml
token:
  login-mode: MULTI  # 多设备登录
  max-devices: 3  # 最多3台设备
  record-login-history: true
```

---

## 9. 迁移建议

### 9.1 迁移步骤

1. **第一阶段：双写模式**
   - 新Token同时写入Redis（新Key）和旧存储（旧Key）
   - 验证时同时检查新旧存储
   - 观察1-2周，确保稳定

2. **第二阶段：切换验证**
   - 验证逻辑优先从Redis读取
   - 如果Redis没有，再从旧存储读取
   - 观察1周，确保无问题

3. **第三阶段：完全切换**
   - 只从Redis读取
   - 停止写入旧存储
   - 清理旧数据

### 9.2 兼容性处理

- 旧Token在过期前仍然有效
- 新登录自动使用新方案
- 逐步迁移，无需强制用户重新登录

---

**文档版本**：v1.0  
**最后更新**：2024-01-01  
**作者**：SmartAlumniRecord

