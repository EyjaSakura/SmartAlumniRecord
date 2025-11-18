package com.szu.alumni.framework.auth.util;

import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.DigestUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;

/**
 * 设备工具类
 * 提供设备ID生成、设备类型检测等功能
 *
 * @author SmartAlumniRecord
 */
@Slf4j
public class DeviceUtil {

    public static DeviceInfo getDeviceInfo() {
        // 获取HTTP请求对象（用于获取设备信息）
        HttpServletRequest request = null;
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                request = attributes.getRequest();
            }
        } catch (Exception e) {
            throw new RuntimeException("获取HTTP请求对象失败");
        }
        return DeviceInfo.builder()
                .deviceId(generateDeviceId(request))
                .deviceType(detectDeviceType(request))
                .deviceName(detectDeviceName(request))
                .ip(getClientIp(request))
                .build();
    }




    /**
     * 生成设备ID
     * 基于设备指纹生成
     *
     * @param request HTTP请求
     * @return 设备ID
     */
    public static String generateDeviceId(HttpServletRequest request) {
        //基于设备指纹生成
        String userAgent = getUserAgent(request);
        String ip = getClientIp(request);
        String fingerprint = (userAgent != null ? userAgent : "") + ip;
        
        if (StringUtils.hasText(fingerprint)) {
            return "device_" + DigestUtil.md5Hex(fingerprint);
        }

        // 基于UUID生成（兜底方案）
        return "device_" + IdUtil.simpleUUID();
    }

    /**
     * 获取userAgent
     */
    public static String getUserAgent(HttpServletRequest request) {
        return request.getHeader("User-Agent");
    }

    /**
     * 检测设备类型
     *
     * @param request HTTP请求
     * @return 设备类型：WEB、MOBILE、TABLET
     */
    public static String detectDeviceType(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            return "WEB";
        }

        // 移动设备关键词集合
        final List<String> MOBILE_KEYWORDS = Arrays.asList(
                "mobile", "android", "iphone", "ipod", "blackberry", "windows phone",
                "opera mini", "opera mobi", "ucweb", "mobile safari", "mobi"
        );
        // 平板设备关键词集合
        final List<String> TABLET_KEYWORDS = Arrays.asList("ipad", "tablet", "playbook", "kindle", "nexus 7", "nexus 10", "surface");

        String ua = userAgent.toLowerCase();

        // 优先检测平板设备（因为平板也可能包含移动设备的关键词）
        boolean isTablet = TABLET_KEYWORDS.stream().anyMatch(ua::contains);
        // 检测移动设备
        boolean isMobile = MOBILE_KEYWORDS.stream().anyMatch(ua::contains);
        // 返回设备类型
        return isTablet ? "TABLET" : (isMobile ? "MOBILE" : "WEB");
    }

    /**
     * 检测设备名称
     *
     * @param request HTTP请求
     * @return 设备名称
     */
    public static String detectDeviceName(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            return "未知设备";
        }

        String ua = userAgent.toLowerCase();
        
        // 检测浏览器
        if (ua.contains("chrome") && !ua.contains("edg")) {
            return "Chrome浏览器";
        } else if (ua.contains("firefox")) {
            return "Firefox浏览器";
        } else if (ua.contains("safari") && !ua.contains("chrome")) {
            return "Safari浏览器";
        } else if (ua.contains("edg")) {
            return "Edge浏览器";
        } else if (ua.contains("opera") || ua.contains("opr")) {
            return "Opera浏览器";
        } else if (ua.contains("msie") || ua.contains("trident")) {
            return "IE浏览器";
        } else if (ua.contains("mobile")) {
            return "移动浏览器";
        }

        return "小程序";
    }

    /**
     * 获取客户端IP地址
     *
     * @param request HTTP请求
     * @return IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 处理多个IP的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip != null ? ip : "unknown";
    }
}

