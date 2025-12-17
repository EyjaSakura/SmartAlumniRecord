package com.szu.alumni.component.retrofit.http;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import com.szu.alumni.component.common.dto.map.response.DistrictInfo;
import com.szu.alumni.component.common.dto.map.response.TencentMapResponse;
import retrofit2.http.GET;
import retrofit2.http.Query;

import java.util.List;

/**
 * 腾讯地图 HTTP 客户端接口
 * 提供行政区划查询能力
 * 
 * @author SmartAlumniRecord
 */
@RetrofitClient(
    baseUrl = "${tencent.map.base-url:https://apis.map.qq.com}",
    connectTimeoutMs = 10000,
    readTimeoutMs = 30000,
    writeTimeoutMs = 30000
)
public interface TencentMapHttpClient {
    
    /**
     * 获取省市区列表
     * 
     * @param key 腾讯地图API密钥
     * @param structType 返回数据结构类型（1:省市区三级；2:省市二级；3:省级）
     * @param output 返回格式（json或jsonp）
     * @param callback JSONP回调函数名
     * @return 行政区划列表
     */
    @GET("/ws/district/v1/list")
    TencentMapResponse<List<DistrictInfo>> getDistrictList(
            @Query("key") String key,
            @Query("struct_type") String structType,
            @Query("output") String output,
            @Query("callback") String callback
    );
    
    /**
     * 获取下级行政区划
     * 
     * @param key 腾讯地图API密钥
     * @param id 父级行政区划ID（不传或传空表示获取全国省级列表）
     * @param getPolygon 是否返回行政区划轮廓点串（0:不返回；1:返回）
     * @param maxOffset 轮廓点串的抽稀精度
     * @param output 返回格式（json或jsonp）
     * @param callback JSONP回调函数名
     * @return 下级行政区划列表
     */
    @GET("/ws/district/v1/getchildren")
    TencentMapResponse<List<DistrictInfo>> getDistrictChildren(
            @Query("key") String key,
            @Query("id") String id,
            @Query("get_polygon") String getPolygon,
            @Query("max_offset") String maxOffset,
            @Query("output") String output,
            @Query("callback") String callback
    );
}

