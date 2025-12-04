# Token管理配置说明

## 配置文件位置

在 `application.yml` 或 Nacos 配置中心添加以下配置：

```yaml
# JWT配置
jwt:
  secret: SmartAlumniRecordSecretKeyForJWT2024
  expiration: 604800000  # 7天（毫秒）
  header: Authorization
  token-prefix: "Bearer "

# Token管理配置
token:
  # 登录模式：SINGLE（单点登录）或 MULTI（多设备登录）
  login-mode: MULTI
  # 最大设备数量（多设备模式）
  max-devices: 3
  # Token刷新阈值（剩余时间小于此值时可以刷新，单位：毫秒）
  refresh-threshold: 86400000  # 1天（毫秒）
  # 是否记录登录历史
  record-login-history: true
```

## 配置说明

### login-mode（登录模式）

- **SINGLE**：单点登录模式
  - 同一用户在同一时间只能有一个有效的Token
  - 新登录会自动踢出旧设备
  - 适合高安全性要求的场景

- **MULTI**：多设备登录模式（推荐）
  - 同一用户可以同时在多个设备登录
  - 最多允许 `max-devices` 台设备同时在线
  - 超过限制时，自动删除最旧的设备
  - 适合大多数业务场景

### max-devices（最大设备数量）

- 仅在 `login-mode: MULTI` 时生效
- 默认值：3
- 建议值：
  - 个人应用：5-10
  - 企业应用：3-5
  - 高安全应用：1-2

### refresh-threshold（刷新阈值）

- Token剩余时间小于此值时，网关会自动续期
- 单位：毫秒
- 默认值：86400000（1天）
- 建议值：
  - 7天Token：1天（86400000）
  - 30天Token：3天（259200000）

### record-login-history（记录登录历史）

- 是否记录用户的登录历史
- 默认值：true
- 如果为false，则不记录设备信息，节省Redis存储空间

## 使用示例

### 1. 登录接口

```http
POST /auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "123456"
}
```

**响应**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 123456,
    "username": "testuser",
    "nickname": "测试用户"
  }
}
```

### 2. 登出接口

```http
POST /auth/logout
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 3. 获取设备列表

```http
GET /token/devices
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**响应**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "deviceId": "device_123456",
      "deviceType": "WEB",
      "deviceName": "Chrome浏览器",
      "loginTime": 1704067200000,
      "lastAccessTime": 1704067200000,
      "ip": "192.168.1.100"
    }
  ]
}
```

### 4. 踢出指定设备

```http
DELETE /token/devices/device_123456
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 5. 强制下线用户（管理员功能）

```http
POST /token/force-logout/123456
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## 功能特性

### ✅ 多设备登录支持

- 默认支持最多3台设备同时在线
- 新设备登录时，如果超过限制，自动删除最旧的设备
- 可以查看和管理所有登录设备

### ✅ Token自动续期

- 网关拦截器自动检测Token过期时间
- 如果剩余时间小于1天，自动续期7天
- 无需用户重新登录

### ✅ 设备管理

- 查看所有登录设备
- 踢出指定设备
- 踢出其他所有设备
- 强制下线用户

### ✅ 安全性

- Token存储在Redis中，支持主动撤销
- 支持强制下线功能
- 支持设备数量限制

## 注意事项

1. **Token有效期**：JWT Token本身的有效期是7天，Redis中的Token也是7天
2. **续期机制**：续期只延长Redis中的过期时间，不重新生成JWT Token
3. **设备识别**：优先使用请求头 `X-Device-Id`，如果没有则基于设备指纹生成
4. **性能考虑**：每次请求都会更新最后访问时间，对Redis有一定压力，但影响很小

