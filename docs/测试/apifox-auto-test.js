/**
 * Apifox 自动化测试脚本
 * 功能：批量注册1000个用户 → 自动登录 → 点赞帖子ID=5
 * 
 * 使用方法：
 * 1. 在Apifox中创建一个新的"测试用例"
 * 2. 将此脚本复制到"Pre-request Script"中
 * 3. 设置环境变量：BASE_URL、POST_ID、PASSWORD
 * 4. 点击运行
 * 
 * @author SmartAlumniRecord
 * @date 2025-11-28
 */

// ==================== 配置区 ====================
const CONFIG = {
    BASE_URL: pm.environment.get("BASE_URL") || "http://localhost:9000",
    TOTAL_USERS: 1000,           // 总用户数
    PASSWORD: "123456",          // 统一密码
    POST_ID: 5,                  // 要点赞的帖子ID
    CONCURRENT_BATCH: 10,        // 每批并发数
    DELAY_MS: 100,               // 每次请求延迟（毫秒）
    ENABLE_LOG: true             // 是否启用详细日志
};

// ==================== 主函数 ====================
async function main() {
    console.log('='.repeat(60));
    console.log('🚀 Apifox 自动化测试开始');
    console.log('='.repeat(60));
    console.log(`📊 配置信息:`);
    console.log(`   - 服务地址: ${CONFIG.BASE_URL}`);
    console.log(`   - 用户数量: ${CONFIG.TOTAL_USERS}`);
    console.log(`   - 目标帖子: ID=${CONFIG.POST_ID}`);
    console.log(`   - 并发批次: ${CONFIG.CONCURRENT_BATCH}`);
    console.log(`   - 请求延迟: ${CONFIG.DELAY_MS}ms`);
    console.log('='.repeat(60));
    
    const startTime = Date.now();
    const results = {
        total: CONFIG.TOTAL_USERS,
        success: 0,
        fail: 0,
        registerFail: 0,
        loginFail: 0,
        likeFail: 0,
        errors: []
    };
    
    // 分批处理
    for (let i = 0; i < CONFIG.TOTAL_USERS; i++) {
        try {
            await processOneUser(i + 1, results);
            
            // 延迟
            if (CONFIG.DELAY_MS > 0) {
                await sleep(CONFIG.DELAY_MS);
            }
            
            // 每100个用户显示一次进度
            if ((i + 1) % 100 === 0) {
                showProgress(i + 1, CONFIG.TOTAL_USERS, results, startTime);
            }
            
        } catch (error) {
            results.fail++;
            results.errors.push(`用户${i + 1}: ${error.message}`);
            logError(`用户${i + 1}`, error.message);
        }
    }
    
    // 显示最终结果
    showFinalResults(results, startTime);
}

// ==================== 处理单个用户 ====================
async function processOneUser(index, results) {
    // 生成唯一用户名
    const username = generateUsername(index);
    const nickname = `测试用户${index}`;
    
    logInfo(`[${index}/${CONFIG.TOTAL_USERS}] 开始处理: ${username}`);
    
    // 1. 注册用户
    const registerResult = await registerUser(username, CONFIG.PASSWORD, nickname);
    if (!registerResult.success) {
        results.registerFail++;
        results.fail++;
        throw new Error(`注册失败: ${registerResult.message || '未知错误'}`);
    }
    logSuccess(`[${index}] ✅ 注册成功: ${username}`);
    
    // 2. 登录获取Token
    const loginResult = await loginUser(username, CONFIG.PASSWORD);
    if (!loginResult.success || !loginResult.token) {
        results.loginFail++;
        results.fail++;
        throw new Error(`登录失败: ${loginResult.message || '未知错误'}`);
    }
    const token = loginResult.token;
    logSuccess(`[${index}] ✅ 登录成功: ${username}`);
    
    // 3. 点赞帖子
    const likeResult = await likePost(CONFIG.POST_ID, token);
    if (!likeResult.success) {
        results.likeFail++;
        results.fail++;
        throw new Error(`点赞失败: ${likeResult.message || '未知错误'}`);
    }
    logSuccess(`[${index}] ✅ 点赞成功: ${username} → PostID=${CONFIG.POST_ID}`);
    
    results.success++;
}

// ==================== API 调用函数 ====================

/**
 * 注册用户
 */
async function registerUser(username, password, nickname) {
    const url = `${CONFIG.BASE_URL}/api/v1/auth/register`;
    const body = {
        username: username,
        password: password,
        nickname: nickname
    };
    
    return sendRequest('POST', url, body);
}

/**
 * 用户登录
 */
async function loginUser(username, password) {
    const url = `${CONFIG.BASE_URL}/api/v1/auth/login`;
    const body = {
        username: username,
        password: password
    };
    
    return sendRequest('POST', url, body);
}

/**
 * 点赞帖子
 */
async function likePost(postId, token) {
    const url = `${CONFIG.BASE_URL}/api/v1/community/posts/${postId}/like`;
    const headers = {
        'Authorization': `Bearer ${token}`
    };
    
    return sendRequest('POST', url, null, headers);
}

/**
 * 通用请求发送函数
 */
function sendRequest(method, url, body = null, customHeaders = {}) {
    return new Promise((resolve) => {
        const options = {
            method: method,
            url: url,
            header: {
                'Content-Type': 'application/json',
                ...customHeaders
            }
        };
        
        if (body) {
            options.body = {
                mode: 'raw',
                raw: JSON.stringify(body)
            };
        }
        
        pm.sendRequest(options, function (err, response) {
            if (err) {
                resolve({ 
                    success: false, 
                    message: err.message || '请求失败' 
                });
                return;
            }
            
            try {
                const data = response.json();
                
                // 检查业务状态码
                if (data.code === 200) {
                    const result = {
                        success: true,
                        data: data.data,
                        message: data.message
                    };
                    
                    // 如果是登录接口，提取token
                    if (data.data && data.data.token) {
                        result.token = data.data.token;
                    }
                    
                    resolve(result);
                } else {
                    resolve({
                        success: false,
                        message: data.message || `业务错误: code=${data.code}`
                    });
                }
            } catch (parseError) {
                resolve({
                    success: false,
                    message: '响应解析失败: ' + parseError.message
                });
            }
        });
    });
}

// ==================== 工具函数 ====================

/**
 * 生成唯一用户名
 */
function generateUsername(index) {
    const timestamp = Date.now();
    const random = Math.random().toString(36).substring(2, 8);
    return `testuser_${timestamp}_${random}_${index}`;
}

/**
 * 延迟函数
 */
function sleep(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

/**
 * 显示进度
 */
function showProgress(current, total, results, startTime) {
    const elapsed = ((Date.now() - startTime) / 1000).toFixed(1);
    const progress = ((current / total) * 100).toFixed(1);
    const successRate = current > 0 ? ((results.success / current) * 100).toFixed(1) : 0;
    
    console.log('-'.repeat(60));
    console.log(`📊 进度报告 [${current}/${total}] - ${progress}%`);
    console.log(`   ✅ 成功: ${results.success} (${successRate}%)`);
    console.log(`   ❌ 失败: ${results.fail}`);
    console.log(`   ⏱️  耗时: ${elapsed}秒`);
    console.log(`   📈 速率: ${(current / elapsed).toFixed(1)} 用户/秒`);
    console.log('-'.repeat(60));
}

/**
 * 显示最终结果
 */
function showFinalResults(results, startTime) {
    const totalTime = ((Date.now() - startTime) / 1000).toFixed(1);
    const successRate = ((results.success / results.total) * 100).toFixed(2);
    
    console.log('='.repeat(60));
    console.log('🎉 测试完成！');
    console.log('='.repeat(60));
    console.log(`📊 统计结果:`);
    console.log(`   总计: ${results.total} 个用户`);
    console.log(`   成功: ${results.success} (${successRate}%)`);
    console.log(`   失败: ${results.fail}`);
    console.log(`   └─ 注册失败: ${results.registerFail}`);
    console.log(`   └─ 登录失败: ${results.loginFail}`);
    console.log(`   └─ 点赞失败: ${results.likeFail}`);
    console.log('');
    console.log(`⏱️  总耗时: ${totalTime} 秒`);
    console.log(`📈 平均速率: ${(results.total / totalTime).toFixed(2)} 用户/秒`);
    console.log('='.repeat(60));
    
    // 显示错误详情
    if (results.errors.length > 0) {
        console.log('');
        console.log('❌ 错误详情:');
        results.errors.slice(0, 10).forEach(error => {
            console.error(`   ${error}`);
        });
        if (results.errors.length > 10) {
            console.log(`   ... 还有 ${results.errors.length - 10} 个错误未显示`);
        }
    }
    
    // 保存结果到环境变量
    pm.environment.set('test_results', JSON.stringify({
        total: results.total,
        success: results.success,
        fail: results.fail,
        successRate: successRate,
        totalTime: totalTime,
        timestamp: new Date().toISOString()
    }));
}

// ==================== 日志函数 ====================

function logInfo(message) {
    if (CONFIG.ENABLE_LOG) {
        console.log(`ℹ️  ${message}`);
    }
}

function logSuccess(message) {
    if (CONFIG.ENABLE_LOG) {
        console.log(`✅ ${message}`);
    }
}

function logError(user, message) {
    console.error(`❌ ${user}: ${message}`);
}

// ==================== 执行入口 ====================
console.log('⚙️  脚本加载完成，开始执行...\n');
main().catch(error => {
    console.error('💥 脚本执行失败:', error.message);
    console.error(error.stack);
});
