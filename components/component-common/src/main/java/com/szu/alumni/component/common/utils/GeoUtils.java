package com.szu.alumni.component.common.utils;

/**
 * 地理位置工具类
 * 提供距离计算、位置模糊化等功能
 * 
 * @author SmartAlumniRecord
 */
public class GeoUtils {
    
    /**
     * 地球半径（米）
     */
    private static final double EARTH_RADIUS = 6371000;
    
    /**
     * 计算两点间距离（Haversine公式）
     * 适用于球面距离计算，精度较高
     * 
     * @param lng1 经度1
     * @param lat1 纬度1
     * @param lng2 经度2
     * @param lat2 纬度2
     * @return 距离（米）
     */
    public static int calculateDistance(double lng1, double lat1, double lng2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);
        
        double s = 2 * Math.asin(Math.sqrt(
            Math.pow(Math.sin(a / 2), 2) +
            Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)
        ));
        
        return (int) Math.round(s * EARTH_RADIUS);
    }
    
    /**
     * 位置模糊化处理
     * 根据隐私级别对位置进行偏移
     * 
     * @param longitude 原始经度
     * @param latitude  原始纬度
     * @param level     模糊级别：1-精确(10米) 2-模糊到区(1公里) 3-模糊到市(5公里)
     * @return [模糊经度, 模糊纬度]
     */
    public static double[] fuzzyLocation(double longitude, double latitude, int level) {
        // 根据级别确定偏移量（经纬度）
        double offset = switch (level) {
            case 1 -> 0.0001;  // 约10米
            case 2 -> 0.01;    // 约1公里
            case 3 -> 0.05;    // 约5公里
            default -> 0.001;  // 默认约100米
        };
        
        // 添加随机偏移（-offset ~ +offset）
        double fuzzyLng = longitude + (Math.random() - 0.5) * offset * 2;
        double fuzzyLat = latitude + (Math.random() - 0.5) * offset * 2;
        
        return new double[]{fuzzyLng, fuzzyLat};
    }
    
    /**
     * 计算矩形范围的四个顶点（用于数据库范围查询）
     * 
     * @param lng            中心点经度
     * @param lat            中心点纬度
     * @param radiusInMeters 半径（米）
     * @return [[西南经度, 西南纬度], [东北经度, 东北纬度]]
     */
    public static double[][] calculateBounds(double lng, double lat, int radiusInMeters) {
        // 纬度1度约111公里
        double latOffset = radiusInMeters / 111000.0;
        // 经度偏移需要考虑纬度影响
        double lngOffset = radiusInMeters / (111000.0 * Math.cos(Math.toRadians(lat)));
        
        return new double[][]{
            {lng - lngOffset, lat - latOffset}, // 西南
            {lng + lngOffset, lat + latOffset}  // 东北
        };
    }
    
    /**
     * 验证经纬度是否合法
     * 
     * @param longitude 经度
     * @param latitude  纬度
     * @return 是否合法
     */
    public static boolean isValidCoordinate(double longitude, double latitude) {
        return longitude >= -180 && longitude <= 180 && latitude >= -90 && latitude <= 90;
    }
    
    /**
     * 格式化距离显示
     * 
     * @param meters 距离（米）
     * @return 格式化后的距离字符串
     */
    public static String formatDistance(int meters) {
        if (meters < 1000) {
            return meters + "米";
        } else if (meters < 10000) {
            return String.format("%.1f公里", meters / 1000.0);
        } else {
            return String.format("%.0f公里", meters / 1000.0);
        }
    }
}

