# Cursor / Windows 下 Java 服务中文日志乱码问题

> 用途：换新对话时把本文丢给助手，继续处理编码问题。  
> 业务上下文（积分 P0 等）与本文无关，可分开跟进。  
> 最后更新：2026-08-10

---

## 1. 现象

在 Cursor 中启动 Spring Boot 服务（如 `AuthApplication`）时：

- **英文日志正常**（如 `Started AuthApplication`、`Tomcat started on port 9001`）
- **中文日志乱码**，典型形态：

| 终端显示（乱码） | 实际含义 |
|------------------|----------|
| `寮€濮嬪姞杞?Lua 鑴氭湰` | 开始加载 Lua 脚本 |
| `璁よ瘉鏈嶅姟鍚姩鎴愬姛锛佺鍙ｏ細9001` | 认证服务启动成功！端口：9001 |

乱码特征：**UTF-8 中文被按 GBK（或相反）解读** 的典型 mojibake。

服务本身往往已启动成功，乱码主要是**显示问题**，不代表业务一定失败。

---

## 2. 根因（结论）

中文 Windows + Cursor Java 扩展常见错位：

1. **JVM 输出编码**（`file.encoding` / `stdout.encoding`）  
2. **终端 / Debug Console 解读编码**（系统常为 GBK/CP936；`chcp 65001` 为 UTF-8）

两者不一致 → 中文乱码。

额外坑：

- 点类上的 **小三角 Run** 走的是 **Java 扩展调试启动**，**不一定继承**普通终端里的 `JAVA_TOOL_OPTIONS`。
- 默认可能打到 **Debug Console**，不受 PowerShell 里 `chcp 65001` 影响。
- 日志里若**没有** `Picked up JAVA_TOOL_OPTIONS: ...`，说明该次 Java 进程没吃到终端环境变量。

---

## 3. 涉及文件（当前仓库状态）

| 文件 | 作用 |
|------|------|
| `.vscode/settings.json` | 工作区：Java Debug 默认 console / vmArgs |
| `.vscode/launch.json` | Auth / Community / Gateway 启动项 + vmArgs + console |

### 当前配置（2026-08-10）

**`.vscode/settings.json` 关键片段：**

```json
{
  "java.debug.settings.console": "integratedTerminal",
  "java.debug.settings.vmArgs": "-Dfile.encoding=UTF-8 -Dstdout.encoding=GBK -Dstderr.encoding=GBK -Dsun.stdout.encoding=GBK -Dsun.stderr.encoding=GBK -Dlogging.charset.console=GBK"
}
```

**思路：**

- `file.encoding=UTF-8`：读源码/配置仍用 UTF-8（避免整库改 GBK 影响 Nacos/YAML）
- `stdout/stderr=GBK`：对齐 JVM `System.out`（对 Logback 往往不够）
- `logging.charset.console=GBK`：**真正改 Spring Boot / Logback 控制台编码器**（方案 E 无效后的关键补丁）
- `console: integratedTerminal`：日志打到集成终端；小三角也会读 `java.debug.settings.*`

`launch.json` 里三个 Application 同样配置了 `console` + 相同 `vmArgs`。

---

## 4. 已尝试过的方案与结果

| 方案 | 做法 | 结果 |
|------|------|------|
| A. 仅改终端 | `chcp 65001` + `JAVA_TOOL_OPTIONS=UTF-8`（settings 里配） | 普通终端 `echo`/`chcp` 正常；**小三角启动仍乱码**（进程未带上 env） |
| B. vmArgs 全 UTF-8 | `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 ...` | 仍乱码（显示端仍按 GBK 读） |
| C. console → integratedTerminal + UTF-8 | 日志进集成终端 | 用户侧仍见乱码 / 或未完整验证 |
| D. vmArgs 全 GBK | `-Dfile.encoding=GBK` 等 | 某次启动失败：Nacos `alumni-auth.yml does not exist`（疑似与整库 GBK 有关或偶发网络）；**不宜再把 file.encoding 整成 GBK** |
| E. 折中 stdout=GBK | `file.encoding=UTF-8` + `stdout/stderr=GBK` + integratedTerminal | **仍乱码**：argfile 已带上 GBK，但 Logback 仍按 UTF-8 写字节 |
| F. Logback 控制台 GBK | 在 E 基础上加 `-Dlogging.charset.console=GBK` | **当前配置；待用户停旧进程后小三角重启确认** |

---

## 5. 启动失败（勿与乱码混淆）

某次终端出现：

```text
APPLICATION FAILED TO START
... nacos:alumni-auth.yml does not exist
```

含义：连 Nacos（`49.235.189.33:8848`，group `dev-eyja`）时拿不到 `alumni-auth.yml`。  
这是**配置中心/网络/鉴权**问题，不是乱码本身。  
排查：旧 `java.exe` 是否占端口、Nacos 是否可达、控制台是否存在该 dataId。

本地 auth 配置入口：`Platform/application/application-auth/src/main/resources/application.yml`（`spring.config.import` 拉 Nacos）。

---

## 6. 用户期望

- **优先**：点 `AuthApplication.java` 上的 **小三角 Run** 就能看中文（不必每次用「运行和调试」面板）。
- 小三角读取的是 `java.debug.settings.vmArgs` / `java.debug.settings.console`，与 `launch.json` 可并存。

「运行和调试」位置：左侧活动栏播放器图标，或 `Ctrl+Shift+D`（可选，非必须）。

---

## 7. 新对话建议继续做什么

1. 让用户**停干净旧 Java 进程**后，用小三角再启 `AuthApplication`。  
2. 检查新终端：  
   - 是否启动成功（`Started AuthApplication` / 端口 9001）  
   - 中文是否可读（「认证服务启动成功」等）  
   - argfile / 命令行是否含 `-Dlogging.charset.console=GBK`  
3. 若**仍乱码**，可试：  
   - 方案 G：两边 UTF-8——vmArgs 全 UTF-8 + 终端 `chcp 65001` / profile 强制 UTF-8；  
   - 方案 H：在用户级 Cursor `settings.json` 再写一遍 `java.debug.settings.*`；  
   - 方案 I：去掉所有强制 encoding，只留 `integratedTerminal`，观察系统默认。  
4. **不要**再把 `file.encoding` 全局改成 GBK（易牵连 Nacos/UTF-8 配置）。  
5. 乱码修好转后，community / gateway 用同样方式验证。

---

## 8. 相关服务端口（本地）

| 服务 | 主类 | 端口（近期日志） |
|------|------|------------------|
| gateway | `com.szu.alumni.gateway.GatewayApplication` | 9000 |
| auth | `com.szu.alumni.application.auth.AuthApplication` | 9001 |
| community | `com.szu.alumni.application.community.CommunityApplication` | 约 9002 |

---

## 9. 给新助手的一句话

> Windows 中文环境 + Cursor 点小三角跑 Spring Boot，中文日志乱码常是 Logback 控制台 UTF-8 与终端 GBK 不一致；仅设 `stdout.encoding=GBK` 不够。已在 `.vscode` 配 `integratedTerminal` + `file.encoding=UTF-8` + `stdout/stderr=GBK` + **`logging.charset.console=GBK`**。请停旧进程后小三角重启验证；勿再全局 `file.encoding=GBK`。Nacos `alumni-auth.yml does not exist` 是配置中心问题，不是乱码。
