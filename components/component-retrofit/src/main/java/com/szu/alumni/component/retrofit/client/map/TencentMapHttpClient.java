package com.szu.alumni.component.retrofit.client.map;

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
 * <p>接口说明：
 * <ul>
 *   <li>获取省市区列表：返回全国省市区三级行政区划数据</li>
 *   <li>获取下级行政区划：支持获取指定区县其下乡镇/街道（四级）列表</li>
 *   <li>行政区划搜索：根据关键词或adcode搜索行政区划</li>
 * </ul>
 * 
 * <p>说明：超时配置使用全局配置（retrofit-config.yaml），无需在此处单独配置
 * 
 * @author SmartAlumniRecord
 */
@RetrofitClient(baseUrl = "${tencent.map.base-url:https://apis.map.qq.com}")
public interface TencentMapHttpClient {
    
    /**
     * 获取省市区列表
     * 
     * <p>本接口用于获取全部省市区三级行政区划列表
     * 
     * @param key 腾讯地图API密钥
     * @param structType 区划列表结构类型，1:新结构（省市区实际归属嵌套）
     * @param output 返回格式，支持json/jsonp，默认json
     * @param callback JSONP方式回调函数
     * @return 行政区划列表响应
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
     * <p>获取指定行政区划的子级行政区划，支持获取指定区县（三级）其下乡镇/街道（四级）列表
     * 
     * <p>注意：返回的 result 是二维数组，第0项代表一级行政区划，第1项代表二级行政区划，以此类推
     * 
     * @param key 腾讯地图API密钥
     * @param id 父级行政区划ID（adcode），缺省时返回省级
     * @param getPolygon 返回行政区划轮廓点串：0-不返回，1-固定3公里抽稀，2-多种抽稀粒度，3-乡镇/街道轮廓
     * @param maxOffset 轮廓点串的抽稀精度（仅get_polygon=2时支持），单位米，可选：100,500,1000,3000
     * @param output 返回格式，支持json/jsonp，默认json
     * @param callback JSONP方式回调函数
     * @return 下级行政区划列表响应（二维数组）
     */
    @GET("/ws/district/v1/getchildren")
    TencentMapResponse<List<List<DistrictInfo>>> getDistrictChildren(
            @Query("key") String key,
            @Query("id") String id,
            @Query("get_polygon") Integer getPolygon,
            @Query("max_offset") Integer maxOffset,
            @Query("output") String output,
            @Query("callback") String callback
    );
    
    /**
     * 行政区划搜索
     * 
     * <p>根据关键词或行政区划代码搜索行政区划
     * 
     * <p>注意：返回的 result 是二维数组，第0项代表一级行政区划，第1项代表二级行政区划，以此类推
     * 
     * @param key 腾讯地图API密钥
     * @param keyword 搜索关键词：支持文本关键词或多个adcode（英文逗号分隔）
     * @param getPolygon 返回行政区划轮廓点串：0-不返回，1-固定3公里抽稀，2-多种抽稀粒度（仅keyword为单个adcode时生效）
     * @param maxOffset 轮廓点串的抽稀精度（仅get_polygon=2时支持），单位米，可选：100,500,1000,3000
     * @param output 返回格式，支持json/jsonp，默认json
     * @param callback JSONP方式回调函数
     * @return 搜索结果响应（二维数组）
     */
    @GET("/ws/district/v1/search")
    TencentMapResponse<List<List<DistrictInfo>>> searchDistrict(
            @Query("key") String key,
            @Query("keyword") String keyword,
            @Query("get_polygon") Integer getPolygon,
            @Query("max_offset") Integer maxOffset,
            @Query("output") String output,
            @Query("callback") String callback
    );
}

