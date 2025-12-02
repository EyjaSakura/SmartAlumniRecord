#!/usr/bin/env node

/**
 * 批量注册、登录、点赞测试脚本 (Node.js版本)
 * 
 * 功能：
 * 1. 批量注册1000个用户（用户名随机生成，密码123456）
 * 2. 注册成功的用户自动登录
 * 3. 登录的用户去点赞postId=5的帖子
 * 
 * 安装依赖：
 *   npm install axios chalk ora
 * 
 * 运行方式：
 *   node batch-register-login-like.js
 * 
 * 或添加参数：
 *   node batch-register-login-like.js --users=100 --postId=5 --concurrent=10
 * 
 * @author SmartAlumniRecord
 * @date 2025-11-28
 */

const axios = require('axios');

// ==================== 配置区 ====================
const CONFIG = {
    BASE_URL: process.env.BASE_URL || 'http://localhost:9000',
    TOTAL_USERS: parseInt(process.env.USERS) || 1000,
    PASSWORD: process.env.PASSWORD || '123456',
    POST_ID: parseInt(process.env.POST_ID) || 5,
    CONCURRENT: parseInt(process.env.CONCURRENT) || 10,
    DELAY_MS: parseInt(process.env.DELAY) || 50,
    TIMEOUT: 10000,
    RETRY_TIMES: 2
};

// ==================== 全局变量 ====================
const results = {
    total: CONFIG.TOTAL_USERS,
    success: 0,
    fail: 0,
    registerFail: 0,
    loginFail: 0,
    likeFail: 0,
    errors: [],
    users: []
};

let completedCount = 0;
const startTime = Date.now();

// ==================== 主函数 ====================
async function main() {
    printHeader();
    
    console.log('\n🚀 开始批量测试...\n');
    
    // 分批并发处理
    for (let i = 0; i < CONFIG.TOTAL_USERS; i += CONFIG.CONCURRENT) {
        const batch = [];
        const batchEnd = Math.min(i + CONFIG.CONCURRENT, CONFIG.TOTAL_USERS);
        
        // 创建一批任务
        for (let j = i; j < batchEnd; j++) {
            batch.push(processUser(j + 1));
        }
        
        // 并发执行当前批次
        await Promise.all(batch);
        
        // 显示进度
        printProgress(batchEnd);
        
        // 批次间延迟
        if (batchEnd < CONFIG.TOTAL_USERS && CONFIG.DELAY_MS > 0) {
            await sleep(CONFIG.DELAY_MS);
        }
    }
    
    printResults();
    saveResults();
}

// ==================== 处理单个用户 ====================
async function processUser(index) {
    const username = generateUsername(index);
    const nickname = `测试用户${index}`;
    
    let retryCount = 0;
    
    while (retryCount <= CONFIG.RETRY_TIMES) {
        try {
            // 1. 注册
            await registerUser(username, CONFIG.PASSWORD, nickname);
            
            // 2. 登录
            const token = await loginUser(username, CONFIG.PASSWORD);
            
            // 3. 点赞
            await likePost(CONFIG.POST_ID, token);
            
            // 成功
            results.success++;
            results.users.push({
                index,
                username,
                status: 'success'
            });
            
            completedCount++;
            return;
            
        } catch (error) {
            retryCount++;
            
            if (retryCount > CONFIG.RETRY_TIMES) {
                // 失败
                results.fail++;
                results.errors.push({
                    index,
                    username,
                    error: error.message
                });
                
                // 统计失败类型
                if (error.step === 'register') results.registerFail++;
                else if (error.step === 'login') results.loginFail++;
                else if (error.step === 'like') results.likeFail++;
                
                completedCount++;
                console.error(`❌ [${index}] ${username} 失败: ${error.message}`);
            } else {
                // 重试
                console.log(`⚠️  [${index}] ${username} 失败，重试 ${retryCount}/${CONFIG.RETRY_TIMES}...`);
                await sleep(1000);
            }
        }
    }
}

// ==================== API 调用函数 ====================

/**
 * 注册用户
 */
async function registerUser(username, password, nickname) {
    try {
        const response = await axios.post(
            `${CONFIG.BASE_URL}/api/v1/auth/register`,
            {
                username,
                password,
                nickname
            },
            {
                timeout: CONFIG.TIMEOUT,
                headers: {
                    'Content-Type': 'application/json'
                }
            }
        );
        
        if (response.data.code !== 200 || response.data.data !== true) {
            throw createError('register', `注册失败: ${response.data.message}`);
        }
        
    } catch (error) {
        if (error.step) throw error;
        throw createError('register', error.message);
    }
}

/**
 * 用户登录
 */
async function loginUser(username, password) {
    try {
        const response = await axios.post(
            `${CONFIG.BASE_URL}/api/v1/auth/login`,
            {
                username,
                password
            },
            {
                timeout: CONFIG.TIMEOUT,
                headers: {
                    'Content-Type': 'application/json'
                }
            }
        );
        
        if (response.data.code !== 200 || !response.data.data.token) {
            throw createError('login', `登录失败: ${response.data.message}`);
        }
        
        return response.data.data.token;
        
    } catch (error) {
        if (error.step) throw error;
        throw createError('login', error.message);
    }
}

/**
 * 点赞帖子
 */
async function likePost(postId, token) {
    try {
        const response = await axios.post(
            `${CONFIG.BASE_URL}/api/v1/community/posts/${postId}/like`,
            {},
            {
                timeout: CONFIG.TIMEOUT,
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            }
        );
        
        if (response.data.code !== 200) {
            throw createError('like', `点赞失败: ${response.data.message}`);
        }
        
    } catch (error) {
        if (error.step) throw error;
        throw createError('like', error.message);
    }
}

// ==================== 工具函数 ====================

/**
 * 生成唯一用户名
 */
function generateUsername(index) {
    const timestamp = Date.now();
    const random = Math.random().toString(36).substring(2, 8);
    return `test_${timestamp}_${random}_${index}`;
}

/**
 * 创建自定义错误
 */
function createError(step, message) {
    const error = new Error(message);
    error.step = step;
    return error;
}

/**
 * 延迟函数
 */
function sleep(ms) {
    return new Promise(resolve => setTimeout(resolve, ms));
}

/**
 * 打印头部信息
 */
function printHeader() {
    console.log('\n' + '='.repeat(70));
    console.log('  批量注册、登录、点赞自动化测试工具');
    console.log('='.repeat(70));
    console.log(`
  📊 配置信息:
     • 服务地址: ${CONFIG.BASE_URL}
     • 用户数量: ${CONFIG.TOTAL_USERS}
     • 目标帖子: ID=${CONFIG.POST_ID}
     • 并发数量: ${CONFIG.CONCURRENT}
     • 请求延迟: ${CONFIG.DELAY_MS}ms
     • 重试次数: ${CONFIG.RETRY_TIMES}
  `);
    console.log('='.repeat(70));
}

/**
 * 打印进度
 */
function printProgress(current) {
    const progress = ((current / CONFIG.TOTAL_USERS) * 100).toFixed(1);
    const elapsed = ((Date.now() - startTime) / 1000).toFixed(1);
    const rate = (current / elapsed).toFixed(1);
    const successRate = current > 0 ? ((results.success / current) * 100).toFixed(1) : 0;
    
    console.log(`
  📈 进度: ${current}/${CONFIG.TOTAL_USERS} (${progress}%)
     ✅ 成功: ${results.success} (${successRate}%)
     ❌ 失败: ${results.fail}
     ⏱️  耗时: ${elapsed}秒
     🚀 速率: ${rate} 用户/秒
  ${'─'.repeat(70)}`);
}

/**
 * 打印最终结果
 */
function printResults() {
    const totalTime = ((Date.now() - startTime) / 1000).toFixed(2);
    const successRate = ((results.success / results.total) * 100).toFixed(2);
    const avgRate = (results.total / totalTime).toFixed(2);
    
    console.log('\n' + '='.repeat(70));
    console.log('  🎉 测试完成！');
    console.log('='.repeat(70));
    console.log(`
  📊 统计结果:
     • 总计: ${results.total} 个用户
     • 成功: ${results.success} (${successRate}%)
     • 失败: ${results.fail}
       ├─ 注册失败: ${results.registerFail}
       ├─ 登录失败: ${results.loginFail}
       └─ 点赞失败: ${results.likeFail}
  
  ⏱️  性能数据:
     • 总耗时: ${totalTime} 秒
     • 平均速率: ${avgRate} 用户/秒
  `);
    
    // 显示错误详情
    if (results.errors.length > 0) {
        console.log('  ❌ 错误详情（前10条）:');
        results.errors.slice(0, 10).forEach(err => {
            console.log(`     [${err.index}] ${err.username}: ${err.error}`);
        });
        if (results.errors.length > 10) {
            console.log(`     ... 还有 ${results.errors.length - 10} 个错误未显示`);
        }
        console.log('');
    }
    
    console.log('='.repeat(70) + '\n');
}

/**
 * 保存结果到文件
 */
function saveResults() {
    const fs = require('fs');
    const path = require('path');
    
    const resultData = {
        config: CONFIG,
        results: {
            total: results.total,
            success: results.success,
            fail: results.fail,
            registerFail: results.registerFail,
            loginFail: results.loginFail,
            likeFail: results.likeFail,
            successRate: ((results.success / results.total) * 100).toFixed(2),
            totalTime: ((Date.now() - startTime) / 1000).toFixed(2)
        },
        errors: results.errors,
        timestamp: new Date().toISOString()
    };
    
    const filename = `test-results-${Date.now()}.json`;
    const filepath = path.join(__dirname, filename);
    
    try {
        fs.writeFileSync(filepath, JSON.stringify(resultData, null, 2));
        console.log(`💾 结果已保存到: ${filepath}\n`);
    } catch (error) {
        console.error(`⚠️  保存结果失败: ${error.message}\n`);
    }
}

// ==================== 命令行参数处理 ====================
function parseArgs() {
    const args = process.argv.slice(2);
    args.forEach(arg => {
        if (arg.startsWith('--users=')) {
            CONFIG.TOTAL_USERS = parseInt(arg.split('=')[1]);
        } else if (arg.startsWith('--postId=')) {
            CONFIG.POST_ID = parseInt(arg.split('=')[1]);
        } else if (arg.startsWith('--concurrent=')) {
            CONFIG.CONCURRENT = parseInt(arg.split('=')[1]);
        } else if (arg.startsWith('--delay=')) {
            CONFIG.DELAY_MS = parseInt(arg.split('=')[1]);
        } else if (arg.startsWith('--base-url=')) {
            CONFIG.BASE_URL = arg.split('=')[1];
        }
    });
}

// ==================== 执行入口 ====================
parseArgs();

main().catch(error => {
    console.error('\n💥 脚本执行失败:', error.message);
    console.error(error.stack);
    process.exit(1);
});
