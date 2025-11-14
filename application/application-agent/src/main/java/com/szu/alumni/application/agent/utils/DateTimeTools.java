package com.szu.alumni.application.agent.utils;

import org.springframework.ai.tool.annotation.Tool;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 大模型时间调用工具
 * 用于获取当前系统时间信息
 */
public class DateTimeTools {

    /**
     * 获取当前系统时间
     * 当用户询问"现在几点"、"当前时间"、"今天日期"等时间相关问题时，调用此工具
     * @return 格式化后的当前时间字符串，格式为 yyyy-MM-dd HH:mm:ss
     */
    @Tool(
            description = "获取当前的系统时间，包括日期和时间。" +
                         "当用户询问现在几点、当前时间、今天日期、星期几等时间相关问题时使用此工具。" +
                         "返回格式为：yyyy-MM-dd HH:mm:ss",
            returnDirect = false
    )
    public String getCurrentTime() {
        // 格式化当前时间为易读格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
}
