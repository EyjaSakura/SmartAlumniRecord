# Apifox 自动化测试指南 - 批量注册、登录、点赞

## 📋 测试场景

实现1000个用户的自动化测试流程：
1. ✅ 自动注册1000个用户（用户名随机生成，密码123456）
2. ✅ 注册成功的用户自动登录
3. ✅ 登录的用户去点赞postId=5的帖子

---

## 一、准备工作

### 1.1 确认接口信息

| 接口名称 | 请求方法 | 路径 | 说明 |
|---------|---------|------|------|
| 用户注册 | POST | `/api/v1/auth/register` | 注册新用户 |
| 用户登录 | POST | `/api/v1/auth/login` | 用户登录获取Token |
| 点赞帖子 | POST | `/api/v1/community/posts/{postId}/like` | 对帖子点赞 |

### 1.2 请求参数格式

#### 注册接口
```json
{
  "username": "user001",
  "password": "123456",
  "nickname": "用户001"
}
```

#### 登录接口
```json
{
  "username": "user001",
  "password": "123456"
}
```

#### 点赞接口
- Path参数：`postId` = 5
- Header：`Authorization: Bearer {token}`

---

## 二、Apifox 自动化测试配置

### 2.1 创建环境变量

1. 点击左侧 **环境** 
2. 添加环境变量：

```
BASE_URL = http://localhost:9000  # 根据实际情况修改
POST_ID = 5
PASSWORD = 123456
```

### 2.2 创建自动化测试场景

1. 点击 **自动化测试** → **新建测试用例**
2. 命名：`批量注册登录点赞测试`
3. 选择 **脚本流程**

---

## 三、方案一：使用 Apifox 自动化测试（推荐）

### 3.1 创建测试场景步骤

#### 步骤1：注册接口
- 接口：POST `/api/v1/auth/register`
- 循环次数：1000
- 前置脚本：
```javascript
// 生成随机用户名
const randomNum = Math.floor(Math.random() * 1000000);
const username = `user${randomNum}_${Date.now()}`;
const nickname = `测试用户${randomNum}`;

// 设置环境变量
pm.environment.set("current_username", username);
pm.environment.set("current_nickname", nickname);

// 设置请求体
pm.request.body = {
  username: username,
  password: "123456",
  nickname: nickname
};
```

- 后置脚本：
```javascript
// 检查注册是否成功
pm.test("注册成功", function () {
    const response = pm.response.json();
    pm.expect(response.code).to.equal(200);
    pm.expect(response.data).to.equal(true);
});

// 保存注册成功的用户名到全局变量
const username = pm.environment.get("current_username");
console.log(`✅ 用户注册成功: ${username}`);
```

#### 步骤2：登录接口
- 接口：POST `/api/v1/auth/login`
- 前置脚本：
```javascript
// 使用刚注册的用户名登录
const username = pm.environment.get("current_username");

pm.request.body = {
  username: username,
  password: "123456"
};
```

- 后置脚本：
```javascript
// 检查登录是否成功
pm.test("登录成功", function () {
    const response = pm.response.json();
    pm.expect(response.code).to.equal(200);
    pm.expect(response.data).to.have.property("token");
});

// 提取并保存Token
const response = pm.response.json();
const token = response.data.token;
pm.environment.set("current_token", token);

const username = pm.environment.get("current_username");
console.log(`✅ 用户登录成功: ${username}, Token: ${token.substring(0, 20)}...`);
```

#### 步骤3：点赞接口
- 接口：POST `/api/v1/community/posts/5/like`
- 前置脚本：
```javascript
// 设置Authorization Header
const token = pm.environment.get("current_token");
pm.request.headers.add({
    key: "Authorization",
    value: `Bearer ${token}`
});
```

- 后置脚本：
```javascript
// 检查点赞是否成功
pm.test("点赞成功", function () {
    const response = pm.response.json();
    pm.expect(response.code).to.equal(200);
});

const username = pm.environment.get("current_username");
console.log(`✅ 点赞成功: ${username} 点赞了帖子ID=5`);

// 清理当前用户的环境变量
pm.environment.unset("current_username");
pm.environment.unset("current_nickname");
pm.environment.unset("current_token");
```

### 3.2 配置循环执行

在自动化测试场景中：
1. 选择 **循环执行**
2. 设置循环次数：1000
3. 设置并发数：10（避免服务器压力过大）
4. 设置延迟：100ms

---

## 四、方案二：使用 Pre-request Script（单接口测试）

### 4.1 创建一个集合级别的脚本

在 Apifox 中创建一个新的集合，然后使用以下脚本：

```javascript
/**
 * 批量注册、登录、点赞自动化脚本
 * 使用方法：在集合的 Pre-request Script 中运行
 */

const BASE_URL = pm.environment.get("BASE_URL") || "http://localhost:9000";
const TOTAL_USERS = 1000;
const PASSWORD = "123456";
const POST_ID = 5;

// 主函数
async function main() {
    console.log(`🚀 开始批量测试：注册 ${TOTAL_USERS} 个用户`);
    
    let successCount = 0;
    let failCount = 0;
    
    for (let i = 0; i < TOTAL_USERS; i++) {
        try {
            // 1. 注册用户
            const username = `testuser${Date.now()}_${Math.random().toString(36).substring(7)}`;
            const nickname = `测试用户${i + 1}`;
            
            const registerResult = await registerUser(username, PASSWORD, nickname);
            if (!registerResult.success) {
                console.error(`❌ [${i + 1}/${TOTAL_USERS}] 注册失败: ${username}`);
                failCount++;
                continue;
            }
            console.log(`✅ [${i + 1}/${TOTAL_USERS}] 注册成功: ${username}`);
            
            // 2. 登录用户
            const loginResult = await loginUser(username, PASSWORD);
            if (!loginResult.success) {
                console.error(`❌ [${i + 1}/${TOTAL_USERS}] 登录失败: ${username}`);
                failCount++;
                continue;
            }
            const token = loginResult.token;
            console.log(`✅ [${i + 1}/${TOTAL_USERS}] 登录成功: ${username}`);
            
            // 3. 点赞帖子
            const likeResult = await likePost(POST_ID, token);
            if (!likeResult.success) {
                console.error(`❌ [${i + 1}/${TOTAL_USERS}] 点赞失败: ${username}`);
                failCount++;
                continue;
            }
            console.log(`✅ [${i + 1}/${TOTAL_USERS}] 点赞成功: ${username} -> 帖子ID=${POST_ID}`);
            
            successCount++;
            
            // 延迟100ms，避免请求过快
            await sleep(100);
            
        } catch (error) {
            console.error(`❌ [${i + 1}/${TOTAL_USERS}] 发生错误:`, error.message);
            failCount++;
        }
    }
    
    console.log(`\n📊 测试完成！`);
    console.log(`✅ 成功: ${successCount}/${TOTAL_USERS}`);
    console.log(`❌ 失败: ${failCount}/${TOTAL_USERS}`);
}

// 注册用户
async function registerUser(username, password, nickname) {
    const url = `${BASE_URL}/api/v1/auth/register`;
    const options = {
        method: 'POST',
        url: url,
        header: {
            'Content-Type': 'application/json'
        },
        body: {
            mode: 'raw',
            raw: JSON.stringify({
                username: username,
                password: password,
                nickname: nickname
            })
        }
    };
    
    return new Promise((resolve) => {
        pm.sendRequest(options, function (err, response) {
            if (err) {
                resolve({ success: false, error: err });
            } else {
                const data = response.json();
                resolve({ 
                    success: data.code === 200 && data.data === true,
                    data: data
                });
            }
        });
    });
}

// 登录用户
async function loginUser(username, password) {
    const url = `${BASE_URL}/api/v1/auth/login`;
    const options = {
        method: 'POST',
        url: url,
        header: {
            'Content-Type': 'application/json'
        },
        body: {
            mode: 'raw',
            raw: JSON.stringify({
                username: username,
                password: password
            })
        }
    };
    
    return new Promise((resolve) => {
        pm.sendRequest(options, function (err, response) {
            if (err) {
                resolve({ success: false, error: err });
            } else {
                const data = response.json();
                if (data.code === 200 && data.data && data.data.token) {
                    resolve({ 
                        success: true,
                        token: data.data.token,
                        data: data
                    });
                } else {
                    resolve({ success: false, data: data });
                }
            }
        });
    });
}

// 点赞帖子
async function likePost(postId, token) {
    const url = `${BASE_URL}/api/v1/community/posts/${postId}/like`;
    const options = {
        method: 'POST',
        url: url,
        header: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        }
    };
    
    return new Promise((resolve) => {
        pm.sendRequest(options, function (err, response) {
            if (err) {
                resolve({ success: false, error: err });
            } else {
                const data = response.json();
                resolve({ 
                    success: data.code === 200,
                    data: data
                });
            }
        });
    });
}

// 延迟函数
function sleep(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

// 执行主函数
main();
```

---

## 五、方案三：使用外部脚本（Node.js）

如果Apifox的脚本执行有限制，可以使用独立的Node.js脚本：

### 5.1 创建 `batch-test.js`

```javascript
const axios = require('axios');

const BASE_URL = 'http://localhost:9000';
const TOTAL_USERS = 1000;
const PASSWORD = '123456';
const POST_ID = 5;
const CONCURRENT = 10; // 并发数

// 主函数
async function main() {
    console.log(`🚀 开始批量测试：注册 ${TOTAL_USERS} 个用户`);
    
    const results = {
        success: 0,
        fail: 0,
        errors: []
    };
    
    // 分批处理，避免并发过高
    for (let i = 0; i < TOTAL_USERS; i += CONCURRENT) {
        const batch = [];
        const end = Math.min(i + CONCURRENT, TOTAL_USERS);
        
        for (let j = i; j < end; j++) {
            batch.push(processUser(j + 1, results));
        }
        
        await Promise.all(batch);
        
        // 显示进度
        console.log(`📊 进度: ${end}/${TOTAL_USERS} | 成功: ${results.success} | 失败: ${results.fail}`);
    }
    
    console.log(`\n✅ 测试完成！`);
    console.log(`总计: ${TOTAL_USERS}`);
    console.log(`成功: ${results.success}`);
    console.log(`失败: ${results.fail}`);
    
    if (results.errors.length > 0) {
        console.log(`\n❌ 错误详情:`);
        results.errors.forEach(err => console.error(err));
    }
}

// 处理单个用户
async function processUser(index, results) {
    const username = `testuser${Date.now()}_${Math.random().toString(36).substring(7)}`;
    const nickname = `测试用户${index}`;
    
    try {
        // 1. 注册
        const registerRes = await axios.post(`${BASE_URL}/api/v1/auth/register`, {
            username,
            password: PASSWORD,
            nickname
        });
        
        if (registerRes.data.code !== 200) {
            throw new Error(`注册失败: ${registerRes.data.message}`);
        }
        
        // 2. 登录
        const loginRes = await axios.post(`${BASE_URL}/api/v1/auth/login`, {
            username,
            password: PASSWORD
        });
        
        if (loginRes.data.code !== 200 || !loginRes.data.data.token) {
            throw new Error(`登录失败: ${loginRes.data.message}`);
        }
        
        const token = loginRes.data.data.token;
        
        // 3. 点赞
        const likeRes = await axios.post(
            `${BASE_URL}/api/v1/community/posts/${POST_ID}/like`,
            {},
            {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            }
        );
        
        if (likeRes.data.code !== 200) {
            throw new Error(`点赞失败: ${likeRes.data.message}`);
        }
        
        console.log(`✅ [${index}] ${username} 完成全流程`);
        results.success++;
        
    } catch (error) {
        console.error(`❌ [${index}] ${username} 失败: ${error.message}`);
        results.fail++;
        results.errors.push(`[${index}] ${username}: ${error.message}`);
    }
}

// 执行
main().catch(console.error);
```

### 5.2 安装依赖并运行

```bash
# 安装依赖
npm install axios

# 运行脚本
node batch-test.js
```

---

## 六、实施步骤（推荐方案）

### Step 1: 在 Apifox 中创建测试用例

1. 打开 Apifox
2. 点击 **自动化测试** → **新建测试用例**
3. 命名：`批量注册登录点赞-1000用户`

### Step 2: 添加测试步骤

按顺序添加三个接口：
1. 注册接口
2. 登录接口  
3. 点赞接口

### Step 3: 配置循环

1. 在测试用例设置中，选择 **循环执行**
2. 循环次数：1000
3. 并发数：10
4. 延迟：100ms

### Step 4: 添加脚本

按照上面 **方案一** 的脚本，分别添加到各个接口的前置/后置脚本中。

### Step 5: 运行测试

点击 **运行** 按钮，查看控制台输出。

---

## 七、注意事项

### 7.1 性能考虑
- ⚠️ **并发控制**：建议并发数不超过20，避免服务器压力过大
- ⚠️ **延迟设置**：每个请求之间建议延迟50-100ms
- ⚠️ **分批执行**：可以分10批，每批100个用户

### 7.2 数据库考虑
- ⚠️ **数据库容量**：1000个用户会产生大量数据
- ⚠️ **索引优化**：确保username字段有唯一索引
- ⚠️ **点赞去重**：注意处理重复点赞的情况

### 7.3 业务逻辑考虑
- ⚠️ **验证码**：如果注册需要验证码，需要mock或跳过
- ⚠️ **限流**：注意接口限流设置（如每分钟100次）
- ⚠️ **重复点赞**：检查是否允许重复点赞

### 7.4 测试数据清理

测试完成后，建议清理测试数据：

```sql
-- 删除测试用户（谨慎操作！）
DELETE FROM tb_user WHERE username LIKE 'testuser%';

-- 删除测试点赞记录
DELETE FROM tb_post_like WHERE user_id IN (
    SELECT id FROM tb_user WHERE username LIKE 'testuser%'
);
```

---

## 八、监控与验证

### 8.1 查看测试结果

在Apifox控制台查看：
- ✅ 成功数量
- ❌ 失败数量
- ⏱️ 平均响应时间
- 📊 错误率

### 8.2 数据库验证

```sql
-- 查看注册用户数
SELECT COUNT(*) FROM tb_user WHERE username LIKE 'testuser%';

-- 查看点赞数
SELECT COUNT(*) FROM tb_post_like WHERE post_id = 5;

-- 查看帖子点赞统计
SELECT like_count FROM tb_post WHERE id = 5;
```

### 8.3 日志监控

查看应用日志：
```bash
# 查看注册日志
tail -f logs/application.log | grep "用户注册"

# 查看点赞日志
tail -f logs/application.log | grep "点赞"
```

---

## 九、常见问题

### Q1: 脚本执行超时
**A:** 减少并发数，增加延迟时间

### Q2: 用户名重复
**A:** 使用时间戳 + 随机数确保唯一性
```javascript
const username = `testuser${Date.now()}_${Math.random().toString(36).substring(7)}`;
```

### Q3: Token过期
**A:** 在点赞接口的前置脚本中检查并重新登录
```javascript
if (!pm.environment.get("current_token")) {
    // 重新登录
}
```

### Q4: 服务器压力大
**A:** 
- 降低并发数（5-10）
- 增加延迟时间（200-500ms）
- 分批执行（每批100-200个）

---

## 十、优化建议

### 10.1 使用数据驱动
在Apifox中使用CSV文件导入用户数据：
```csv
username,password,nickname
user001,123456,用户001
user002,123456,用户002
...
```

### 10.2 添加断言
```javascript
pm.test("响应时间小于500ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(500);
});

pm.test("返回格式正确", function () {
    const response = pm.response.json();
    pm.expect(response).to.have.property("code");
    pm.expect(response).to.have.property("message");
    pm.expect(response).to.have.property("data");
});
```

### 10.3 生成测试报告
Apifox自动生成测试报告，包含：
- 📊 成功率
- ⏱️ 响应时间分布
- 📈 并发性能
- 📝 详细日志

---

## 总结

推荐使用 **方案一：Apifox 自动化测试**，因为：
- ✅ 界面友好，易于配置
- ✅ 自动生成测试报告
- ✅ 支持并发控制
- ✅ 实时查看日志
- ✅ 可以保存和复用

如有疑问，请参考Apifox官方文档：https://www.apifox.cn/help/

---

**文档维护者**：SmartAlumniRecord 测试团队  
**最后更新**：2025-11-28
