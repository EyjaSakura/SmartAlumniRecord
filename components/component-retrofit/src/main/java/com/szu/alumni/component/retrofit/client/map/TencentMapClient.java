package com.szu.alumni.component.retrofit.client.map;

import com.szu.alumni.component.common.dto.map.response.DistrictInfo;
import com.szu.alumni.component.common.dto.map.response.TencentMapResponse;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 腾讯地图业务客户端
 * 
 * <p>功能说明：
 * <ul>
 *   <li>封装腾讯地图API，提供统一的业务接口</li>
 *   <li>自动处理API密钥配置</li>
 *   <li>统一异常处理和响应校验</li>
 *   <li>提供简化版方法，方便快速调用</li>
 *   <li>支持配置热更新（@RefreshScope）</li>
 * </ul>
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RefreshScope
public class TencentMapClient {
    
    @Resource
    private TencentMapHttpClient tencentMapHttpClient;
    
    /**
     * 腾讯地图API密钥（从配置中心读取）
     */
    @Value("${tencent.map.api-key:343BZ-TTHWC-ZMC2Z-ACWTS-6WATT-PWBXI}")
    private String apiKey;
    
    /**
     * 获取省市区列表
     *
     * @return 行政区划列表
     */
    public List<DistrictInfo> getDistrictList() {
        log.info("调用腾讯地图API-获取省市区列表！");
        // 调用腾讯地图API
        TencentMapResponse<List<DistrictInfo>> response =
                tencentMapHttpClient.getDistrictList(apiKey, "1", null, null);
        return getResult(response);
    }

    /**
     * 获取下级行政区列表
     *
     * @return 行政区划列表
     */
    public List<DistrictInfo> getSubDistrictList(String parentId) {
        log.info("调用腾讯地图API-获取下级行政区列表！");
        TencentMapResponse<List<List<DistrictInfo>>> districtChildren =
                tencentMapHttpClient.getDistrictChildren(apiKey, parentId, null, null, null, null);
        List<List<DistrictInfo>> result = getResult(districtChildren);
        return result.getFirst();
    }

    /**
     * 行政区划搜索
     * 
     * @param keyword 搜索关键字
     * @return 搜索结果列表
     */
    public List<DistrictInfo> searchDistrict(String keyword) {
        log.info("调用腾讯地图API-行政区划搜索：keyword={}", keyword);
        // 调用腾讯地图API（返回二维数组）
        TencentMapResponse<List<List<DistrictInfo>>> response =
                tencentMapHttpClient.searchDistrict(apiKey, keyword, null, null, null, null);
        List<List<DistrictInfo>> result = getResult(response);
        return result.getFirst();
    }


    /**
     * 获取结果
     *
     * @param response 响应
     * @return 结果
     */
     private <T> T getResult(TencentMapResponse<T> response) {
         AssertUtil.notNull(response, ResultCode.GET_ADMINISTRATIVE_DIVISION_ERROR, "腾讯地图API响应为空");
         AssertUtil.isTrue(response.isSuccess(), ResultCode.GET_ADMINISTRATIVE_DIVISION_ERROR, response.getMessage());
         return response.getResult();
     }
}

