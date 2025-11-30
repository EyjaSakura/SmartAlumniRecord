package com.szu.alumni.framework.base.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szu.alumni.framework.base.util.JsonUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * JsonUtil 配置类
 * 在 Spring 容器启动时将配置好的 ObjectMapper 注入到 JsonUtil 中
 * 
 * @author SmartAlumniRecord
 */
@Component
@Slf4j
public class JsonUtilConfig {
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 初始化 JsonUtil
     * 将 Spring 配置的 ObjectMapper（支持 Java 8 时间类型）注入到 JsonUtil 静态工具类中
     */
    @PostConstruct
    public void init() {
        JsonUtil.setObjectMapper(objectMapper);
        log.info("JsonUtil 初始化完成，已注入 Spring 配置的 ObjectMapper");
    }
}