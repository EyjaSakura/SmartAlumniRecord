package com.szu.alumni.application.community.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 地图配置属性
 * 
 * @author SmartAlumniRecord
 */
@Data
@Component
@ConfigurationProperties(prefix = "map")
public class MapProperties {
    
    /**
     * 地图提供商：tencent
     */
    private String provider = "tencent";
    
    /**
     * 腾讯地图配置
     */
    private TencentConfig tencent = new TencentConfig();
    
    /**
     * 位置配置
     */
    private LocationConfig location = new LocationConfig();
    
    /**
     * 腾讯地图配置
     */
    @Data
    public static class TencentConfig {
        /**
         * 腾讯地图 Key
         */
        private String key;
        
        /**
         * 腾讯地图密钥
         */
        private String secretKey;
    }
    
    /**
     * 位置配置
     */
    @Data
    public static class LocationConfig {
        /**
         * 默认模糊级别：1-精确 2-模糊到区 3-模糊到市
         */
        private Integer defaultVisibilityLevel = 2;
        
        /**
         * 最大查询半径（米）
         */
        private Integer maxRadius = 50000;
        
        /**
         * 默认查询半径（米）
         */
        private Integer defaultRadius = 5000;
        
        /**
         * 位置缓存过期时间（秒）
         */
        private Long cacheExpire = 3600L;
        
        /**
         * 是否启用 Redis GEO 缓存
         */
        private Boolean enableGeoCache = true;
    }
}

