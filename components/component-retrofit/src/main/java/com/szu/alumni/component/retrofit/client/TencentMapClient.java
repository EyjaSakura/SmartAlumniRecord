package com.szu.alumni.component.retrofit.client;

import com.szu.alumni.component.common.dto.map.request.DistrictChildrenRequest;
import com.szu.alumni.component.common.dto.map.request.DistrictListRequest;
import com.szu.alumni.component.common.dto.map.response.DistrictInfo;
import com.szu.alumni.component.common.dto.map.response.TencentMapResponse;
import com.szu.alumni.component.retrofit.http.TencentMapHttpClient;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 腾讯地图业务客户端
 * 供上游业务服务调用，封装腾讯地图API
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class TencentMapClient {
    
    @Resource
    private TencentMapHttpClient tencentMapHttpClient;
    
    /**
     * 腾讯地图API密钥（从配置中心读取）
     */
    @Value("${tencent.map.api-key:}")
    private String apiKey;
    
    /**
     * 获取省市区列表
     * 
     * @param request 查询请求
     * @return 行政区划列表
     */
    public List<DistrictInfo> getDistrictList(DistrictListRequest request) {
        try {
            log.info("调用腾讯地图API-获取省市区列表：structType={}", request.getStructType());
            
            // 使用配置的API Key
            String key = request.getKey() != null ? request.getKey() : apiKey;
            if (key == null || key.isEmpty()) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "腾讯地图API Key未配置");
            }
            
            // 调用腾讯地图API
            TencentMapResponse<List<DistrictInfo>> response = tencentMapHttpClient.getDistrictList(
                    key,
                    request.getStructType(),
                    request.getOutput() != null ? request.getOutput() : "json",
                    request.getCallback()
            );
            
            // 校验响应
            validateResponse(response);
            
            log.info("获取省市区列表成功，数据量：{}", 
                    response.getResult() != null ? response.getResult().size() : 0);
            
            return response.getResult() != null ? response.getResult() : Collections.emptyList();
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用腾讯地图API失败：{}", e.getMessage(), e);
            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR.getCode(), "获取省市区列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取下级行政区划
     * 
     * @param request 查询请求
     * @return 下级行政区划列表
     */
    public List<DistrictInfo> getDistrictChildren(DistrictChildrenRequest request) {
        try {
            log.info("调用腾讯地图API-获取下级行政区划：parentId={}", request.getId());
            
            // 使用配置的API Key
            String key = request.getKey() != null ? request.getKey() : apiKey;
            if (key == null || key.isEmpty()) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "腾讯地图API Key未配置");
            }
            
            // 调用腾讯地图API
            TencentMapResponse<List<DistrictInfo>> response = tencentMapHttpClient.getDistrictChildren(
                    key,
                    request.getId(),
                    request.getGetPolygon() != null ? request.getGetPolygon() : "0",
                    request.getMaxOffset(),
                    request.getOutput() != null ? request.getOutput() : "json",
                    request.getCallback()
            );
            
            // 校验响应
            validateResponse(response);
            
            log.info("获取下级行政区划成功，数据量：{}", 
                    response.getResult() != null ? response.getResult().size() : 0);
            
            return response.getResult() != null ? response.getResult() : Collections.emptyList();
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用腾讯地图API失败：{}", e.getMessage(), e);
            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR.getCode(), "获取下级行政区划失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取省市区列表（简化版，使用默认参数）
     * 
     * @return 三级省市区列表
     */
    public List<DistrictInfo> getDistrictList() {
        DistrictListRequest request = DistrictListRequest.builder()
                .structType("1")  // 默认返回省市区三级
                .output("json")
                .build();
        return getDistrictList(request);
    }
    
    /**
     * 根据父级ID获取下级行政区划（简化版）
     * 
     * @param parentId 父级ID（为空则获取省级列表）
     * @return 下级行政区划列表
     */
    public List<DistrictInfo> getDistrictChildren(String parentId) {
        DistrictChildrenRequest request = DistrictChildrenRequest.builder()
                .id(parentId)
                .getPolygon("0")  // 默认不返回轮廓
                .output("json")
                .build();
        return getDistrictChildren(request);
    }
    
    /**
     * 获取全国省级列表（简化版）
     * 
     * @return 省级行政区划列表
     */
    public List<DistrictInfo> getProvinceList() {
        return getDistrictChildren("");
    }
    
    /**
     * 校验腾讯地图API响应
     * 
     * @param response API响应
     */
    private void validateResponse(TencentMapResponse<?> response) {
        if (response == null) {
            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR.getCode(), "腾讯地图API响应为空");
        }
        
        if (!response.isSuccess()) {
            String errorMsg = String.format("腾讯地图API调用失败：status=%d, message=%s", 
                    response.getStatus(), response.getMessage());
            log.error(errorMsg);
            throw new BusinessException(ResultCode.THIRD_PARTY_ERROR.getCode(), errorMsg);
        }
    }
}

