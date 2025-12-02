# 📦 Apifox 自动化测试工具包

批量注册、登录、点赞自动化测试工具，支持Apifox和Node.js两种方式。

---

## 📋 功能说明

自动完成以下流程：
1. ✅ 批量注册1000个用户（用户名随机生成，密码123456）
2. ✅ 注册成功的用户自动登录
3. ✅ 登录的用户去点赞postId=5的帖子

---

## 🚀 快速开始

### 方式一：使用 Apifox（推荐）

#### 1. 导入脚本

1. 打开 Apifox
2. 点击 **自动化测试** → **新建测试用例**
3. 命名：`批量注册登录点赞测试`
4. 将 `apifox-auto-test.js` 的内容复制到 **Pre-request Script**

#### 2. 配置环境变量

在 Apifox 环境设置中添加：

```
BASE_URL = http://localhost:9000
POST_ID = 5
PASSWORD = 123456
```

#### 3. 运行测试

点击 **运行** 按钮，查看控制台输出。

#### 4. 查看结果

测试结果会保存在环境变量 `test_results` 中。

---

### 方式二：使用 Node.js 脚本

#### 1. 安装依赖

```bash
cd docs/测试
npm install
```

#### 2. 运行脚本

**基础运行（1000用户）：**
```bash
npm run test
```

**快速测试（100用户）：**
```bash
npm run test:100
```

**自定义参数：**
```bash
node batch-register-login-like.js --users=100 --postId=5 --concurrent=10
```

#### 3. 参数说明

| 参数 | 说明 | 默认值 | 示例 |
|------|------|--------|------|
| `--users` | 用户数量 | 1000 | `--users=100` |
| `--postId` | 帖子ID | 5 | `--postId=10` |
| `--concurrent` | 并发数 | 10 | `--concurrent=20` |
| `--delay` | 延迟(ms) | 50 | `--delay=100` |
| `--base-url` | 服务地址 | http://localhost:9000 | `--base-url=http://api.example.com` |

#### 4. 查看结果

- 控制台会实时显示进度和结果
- 结果会保存到 `test-results-{timestamp}.json` 文件

---

## 📊 输出示例

```
==============================================================
  批量注册、登录、点赞自动化测试工具
==============================================================

  📊 配置信息:
     • 服务地址: http://localhost:9000
     • 用户数量: 1000
     • 目标帖子: ID=5
     • 并发数量: 10
     • 请求延迟: 50ms
     • 重试次数: 2
  
==============================================================

🚀 开始批量测试...

  📈 进度: 100/1000 (10.0%)
     ✅ 成功: 98 (98.0%)
     ❌ 失败: 2
     ⏱️  耗时: 12.3秒
     🚀 速率: 8.1 用户/秒
  ──────────────────────────────────────────────────────────

... (持续输出进度)

==============================================================
  🎉 测试完成！
==============================================================

  📊 统计结果:
     • 总计: 1000 个用户
     • 成功: 987 (98.70%)
     • 失败: 13
       ├─ 注册失败: 5
       ├─ 登录失败: 3
       └─ 点赞失败: 5
  
  ⏱️  性能数据:
     • 总耗时: 123.45 秒
     • 平均速率: 8.10 用户/秒
  
==============================================================
```

---

## 📁 文件说明

```
docs/测试/
├── README.md                          # 本文件
├── Apifox自动化测试指南.md            # 详细教程
├── apifox-auto-test.js                # Apifox脚本（复制到Apifox使用）
├── batch-register-login-like.js       # Node.js独立脚本
├── package.json                       # 依赖配置
└── test-results-{timestamp}.json      # 测试结果（自动生成）
```

---

## ⚙️ 配置说明

### Apifox 脚本配置

在 `apifox-auto-test.js` 中修改 `CONFIG` 对象：

```javascript
const CONFIG = {
    BASE_URL: pm.environment.get("BASE_URL") || "http://localhost:9000",
    TOTAL_USERS: 1000,           // 总用户数
    PASSWORD: "123456",          // 统一密码
    POST_ID: 5,                  // 要点赞的帖子ID
    CONCURRENT_BATCH: 10,        // 每批并发数
    DELAY_MS: 100,               // 每次请求延迟（毫秒）
    ENABLE_LOG: true             // 是否启用详细日志
};
```

### Node.js 脚本配置

使用环境变量或命令行参数：

**环境变量：**
```bash
export BASE_URL=http://localhost:9000
export USERS=1000
export POST_ID=5
export CONCURRENT=10
export DELAY=50

node batch-register-login-like.js
```

**命令行参数：**
```bash
node batch-register-login-like.js \
  --base-url=http://localhost:9000 \
  --users=1000 \
  --postId=5 \
  --concurrent=10 \
  --delay=50
```

---

## 🔧 故障排查

### 问题1：连接超时

**原因：** 服务器未启动或地址错误

**解决：**
```bash
# 检查服务是否启动
curl http://localhost:9000/api/v1/auth/login

# 修改BASE_URL
--base-url=http://your-server:port
```

### 问题2：注册失败率高

**原因：** 用户名重复或服务器压力大

**解决：**
- 降低并发数：`--concurrent=5`
- 增加延迟：`--delay=200`
- 检查数据库索引

### 问题3：点赞失败

**原因：** Token过期或重复点赞

**解决：**
- 检查是否允许重复点赞
- 增加错误处理和重试机制

### 问题4：脚本运行缓慢

**优化建议：**
- 增加并发数：`--concurrent=20`
- 减少延迟：`--delay=0`
- 使用更快的服务器

---

## 📈 性能优化建议

### 1. 并发控制

| 场景 | 并发数 | 延迟 | 预计耗时 |
|------|--------|------|----------|
| 本地测试 | 20 | 0ms | ~50秒 |
| 测试环境 | 10 | 50ms | ~150秒 |
| 生产环境 | 5 | 100ms | ~300秒 |

### 2. 服务器优化

- 增加数据库连接池
- 使用Redis缓存
- 优化SQL查询
- 使用异步处理

### 3. 网络优化

- 使用内网环境
- 减少网络跳转
- 使用HTTP/2

---

## 🧹 测试数据清理

测试完成后清理数据：

```sql
-- 1. 查看测试用户数量
SELECT COUNT(*) FROM tb_user WHERE username LIKE 'test%';

-- 2. 查看测试点赞数量
SELECT COUNT(*) FROM tb_post_like 
WHERE user_id IN (
    SELECT id FROM tb_user WHERE username LIKE 'test%'
);

-- 3. 删除测试点赞记录
DELETE FROM tb_post_like 
WHERE user_id IN (
    SELECT id FROM tb_user WHERE username LIKE 'test%'
);

-- 4. 删除测试用户
DELETE FROM tb_user WHERE username LIKE 'test%';

-- 5. 重置帖子点赞数（如果需要）
UPDATE tb_post SET like_count = (
    SELECT COUNT(*) FROM tb_post_like WHERE post_id = tb_post.id
);
```

---

## 📚 相关文档

- [Apifox自动化测试指南.md](./Apifox自动化测试指南.md) - 详细教程
- [Apifox官方文档](https://www.apifox.cn/help/) - 官方帮助
- [API接口设计文档](../项目规划/规划一%20帖子功能/02-API接口设计文档.md) - 接口文档

---

## ❓ 常见问题

<details>
<summary>1. 如何修改用户名生成规则？</summary>

在脚本中找到 `generateUsername` 函数：

```javascript
function generateUsername(index) {
    // 自定义规则
    return `myprefix_${index}_${Date.now()}`;
}
```
</details>

<details>
<summary>2. 如何添加更多测试步骤？</summary>

在 `processUser` 或 `processOneUser` 函数中添加新的步骤：

```javascript
// 4. 发布评论
await postComment(CONFIG.POST_ID, token, "测试评论");

// 5. 关注用户
await followUser(targetUserId, token);
```
</details>

<details>
<summary>3. 如何保存成功的用户信息？</summary>

在成功后保存到数组或文件：

```javascript
results.users.push({
    username,
    password: CONFIG.PASSWORD,
    token
});

// 保存到文件
fs.writeFileSync('users.json', JSON.stringify(results.users));
```
</details>

---

## 📝 更新日志

### v1.0.0 (2025-11-28)
- ✨ 首次发布
- ✅ 支持Apifox脚本
- ✅ 支持Node.js独立脚本
- ✅ 批量注册、登录、点赞功能
- ✅ 详细的进度和结果统计
- ✅ 错误重试机制
- ✅ 结果保存到文件

---

## 📧 联系方式

如有问题或建议，请联系：SmartAlumniRecord 开发团队

---

**Happy Testing! 🎉**
