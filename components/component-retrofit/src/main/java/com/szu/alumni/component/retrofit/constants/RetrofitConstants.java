package com.szu.alumni.component.retrofit.constants;

/**
 * Retrofit 常量定义
 *
 * @author SZU Alumni Team
 * @since 1.0.0
 */
public interface RetrofitConstants {

    /**
     * 动态 BaseUrl 请求头名称
     */
    String DYNAMIC_BASE_URL_HEADER = "X-Dynamic-BaseUrl";

    /**
     * 默认超时时间（毫秒）
     */
    long DEFAULT_TIMEOUT_MS = 60000L;

    /**
     * 默认连接超时时间（毫秒）
     */
    long DEFAULT_CONNECT_TIMEOUT_MS = 10000L;

    /**
     * 默认读取超时时间（毫秒）
     */
    long DEFAULT_READ_TIMEOUT_MS = 60000L;

    /**
     * 默认写入超时时间（毫秒）
     */
    long DEFAULT_WRITE_TIMEOUT_MS = 60000L;
    
    /**
     * 腾讯地图相关常量
     */
    interface TencentMap {
        /**
         * 腾讯地图API基础URL
         */
        String BASE_URL = "https://apis.map.qq.com";
        
        /**
         * 数据结构类型
         */
        interface StructType {
            /**
             * 省市区三级
             */
            String THREE_LEVEL = "1";
            
            /**
             * 省市二级
             */
            String TWO_LEVEL = "2";
            
            /**
             * 省级
             */
            String ONE_LEVEL = "3";
        }
        
        /**
         * 输出格式
         */
        interface OutputFormat {
            /**
             * JSON格式
             */
            String JSON = "json";
            
            /**
             * JSONP格式
             */
            String JSONP = "jsonp";
        }
        
        /**
         * 是否获取轮廓
         */
        interface GetPolygon {
            /**
             * 不返回轮廓
             */
            String NO = "0";
            
            /**
             * 返回轮廓
             */
            String YES = "1";
        }
    }
}

