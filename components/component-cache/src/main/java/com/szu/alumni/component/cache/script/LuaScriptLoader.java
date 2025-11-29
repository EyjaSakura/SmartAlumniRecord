package com.szu.alumni.component.cache.script;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lua 脚本加载器
 * 负责从 classpath 加载 Lua 脚本并缓存
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class LuaScriptLoader {

    /**
     * Lua 脚本缓存
     * key: 脚本名称
     * value: 脚本内容
     */
    private final Map<String, String> scriptCache = new ConcurrentHashMap<>();

    /**
     * Lua 脚本文件路径前缀
     */
    private static final String LUA_SCRIPT_PATH = "lua/";

    /**
     * 脚本名称常量
     */
    public static final String POST_LIKE_SCRIPT = "post_like";
    public static final String POST_UNLIKE_SCRIPT = "post_unlike";
    public static final String POST_CHECK_AND_LIKE_SCRIPT = "post_check_and_like";

    /**
     * 初始化时预加载所有 Lua 脚本
     */
    @PostConstruct
    public void init() {
        log.info("开始加载 Lua 脚本...");
        try {
            // 预加载所有脚本
            loadScript(POST_LIKE_SCRIPT);
            loadScript(POST_UNLIKE_SCRIPT);
            loadScript(POST_CHECK_AND_LIKE_SCRIPT);
            log.info("Lua 脚本加载完成，共加载 {} 个脚本", scriptCache.size());
        } catch (Exception e) {
            log.error("加载 Lua 脚本失败", e);
            throw new RuntimeException("加载 Lua 脚本失败", e);
        }
    }

    /**
     * 获取 Lua 脚本内容
     *
     * @param scriptName 脚本名称（不含 .lua 后缀）
     * @return 脚本内容
     */
    public String getScript(String scriptName) {
        // 先从缓存获取
        String script = scriptCache.get(scriptName);
        if (script != null) {
            return script;
        }

        // 缓存未命中，动态加载
        synchronized (this) {
            script = scriptCache.get(scriptName);
            if (script != null) {
                return script;
            }
            return loadScript(scriptName);
        }
    }

    /**
     * 从 classpath 加载 Lua 脚本
     *
     * @param scriptName 脚本名称（不含 .lua 后缀）
     * @return 脚本内容
     */
    private String loadScript(String scriptName) {
        try {
            String scriptPath = LUA_SCRIPT_PATH + scriptName + ".lua";
            ClassPathResource resource = new ClassPathResource(scriptPath);
            
            if (!resource.exists()) {
                throw new IllegalArgumentException("Lua 脚本文件不存在: " + scriptPath);
            }

            // 读取脚本内容
            String scriptContent = StreamUtils.copyToString(
                resource.getInputStream(), 
                StandardCharsets.UTF_8
            );

            // 缓存脚本
            scriptCache.put(scriptName, scriptContent);
            log.debug("成功加载 Lua 脚本: {}", scriptPath);

            return scriptContent;
        } catch (IOException e) {
            log.error("加载 Lua 脚本失败: {}", scriptName, e);
            throw new RuntimeException("加载 Lua 脚本失败: " + scriptName, e);
        }
    }

    /**
     * 重新加载指定脚本（用于热更新）
     *
     * @param scriptName 脚本名称
     * @return 新的脚本内容
     */
    public String reloadScript(String scriptName) {
        scriptCache.remove(scriptName);
        return loadScript(scriptName);
    }

    /**
     * 重新加载所有脚本
     */
    public void reloadAllScripts() {
        log.info("开始重新加载所有 Lua 脚本...");
        scriptCache.clear();
        init();
    }

    /**
     * 清除脚本缓存
     */
    public void clearCache() {
        scriptCache.clear();
        log.info("Lua 脚本缓存已清除");
    }

    /**
     * 获取已加载的脚本数量
     *
     * @return 脚本数量
     */
    public int getScriptCount() {
        return scriptCache.size();
    }

    /**
     * 检查脚本是否已加载
     *
     * @param scriptName 脚本名称
     * @return 是否已加载
     */
    public boolean isScriptLoaded(String scriptName) {
        return scriptCache.containsKey(scriptName);
    }
}

