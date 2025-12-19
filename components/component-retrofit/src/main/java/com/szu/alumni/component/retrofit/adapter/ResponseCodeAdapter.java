package com.szu.alumni.component.retrofit.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 响应码适配器
 * 
 * <p>功能说明：
 * <ul>
 *   <li>将第三方响应码转换为系统标准响应码</li>
 *   <li>支持多平台响应码映射</li>
 *   <li>便于统一异常处理</li>
 * </ul>
 * 
 * <p>使用示例：
 * <pre>
 * String systemCode = responseCodeAdapter.adapt("PLATFORM_A", "200");
 * // 返回: "SUCCESS"
 * </pre>
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class ResponseCodeAdapter {

    /**
     * 响应码映射表
     * key: 平台编码
     * value: Map<第三方响应码, 系统响应码>
     */
    private static final Map<String, Map<String, String>> CODE_MAPPING = new HashMap<>();

    static {
        // TODO: 根据实际业务配置响应码映射
        // 示例：平台 A 的响应码映射
        Map<String, String> platformAMapping = new HashMap<>();
        platformAMapping.put("200", "SUCCESS");
        platformAMapping.put("401", "UNAUTHORIZED");
        platformAMapping.put("403", "FORBIDDEN");
        platformAMapping.put("404", "NOT_FOUND");
        platformAMapping.put("500", "INTERNAL_ERROR");
        CODE_MAPPING.put("PLATFORM_A", platformAMapping);
    }

    /**
     * 适配第三方响应码为系统标准响应码
     * 
     * @param platform 平台编码
     * @param thirdPartyCode 第三方响应码
     * @return 系统标准响应码
     */
    public String adapt(String platform, String thirdPartyCode) {
        if (platform == null || thirdPartyCode == null) {
            return "UNKNOWN_ERROR";
        }

        Map<String, String> mapping = CODE_MAPPING.get(platform.toUpperCase());
        if (mapping == null) {
            log.warn("未配置平台响应码映射: {}", platform);
            return "UNKNOWN_ERROR";
        }

        String systemCode = mapping.get(thirdPartyCode);
        if (systemCode == null) {
            log.warn("未找到响应码映射 [platform={}, code={}]", platform, thirdPartyCode);
            return "UNKNOWN_ERROR";
        }

        return systemCode;
    }

    /**
     * 检查响应码是否为成功
     * 
     * @param platform 平台编码
     * @param thirdPartyCode 第三方响应码
     * @return true：成功，false：失败
     */
    public boolean isSuccess(String platform, String thirdPartyCode) {
        String systemCode = adapt(platform, thirdPartyCode);
        return "SUCCESS".equals(systemCode);
    }

    /**
     * 注册平台响应码映射
     * 
     * @param platform 平台编码
     * @param mapping 响应码映射表
     */
    public void registerMapping(String platform, Map<String, String> mapping) {
        if (platform != null && mapping != null) {
            CODE_MAPPING.put(platform.toUpperCase(), mapping);
            log.info("注册平台响应码映射: {}, 共 {} 个映射规则", platform, mapping.size());
        }
    }
}

