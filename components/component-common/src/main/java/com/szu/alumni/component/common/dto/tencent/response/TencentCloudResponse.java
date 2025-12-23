package com.szu.alumni.component.common.dto.tencent.response;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 腾讯云API通用响应包装
 * 
 * <p>响应格式：
 * <pre>
 * {
 *   "Response": {
 *     // 业务字段...
 *     "RequestId": "xxx"
 *   }
 * }
 * </pre>
 * 
 * @author SZU Alumni Team
 */
@Data
@Schema(description = "腾讯云API通用响应")
public class TencentCloudResponse<T> {
    
    @Schema(description = "响应结果")
    @JsonProperty("Response")
    private ResponseData<T> response;
    
    /**
     * 响应数据（业务字段直接在此对象中）
     */
    @Data
    @Schema(description = "响应数据")
    public static class ResponseData<T> {
        
        @Schema(description = "错误信息（调用失败时返回）")
        @JsonProperty("Error")
        private ErrorInfo error;
        
        @Schema(description = "请求唯一ID")
        @JsonProperty("RequestId")
        private String requestId;
        
        /**
         * 动态字段存储（业务字段）
         */
        private Map<String, Object> businessData = new HashMap<>();
        
        /**
         * 捕获所有未映射的字段
         */
        @JsonAnySetter
        public void setBusinessData(String key, Object value) {
            businessData.put(key, value);
        }
        
        /**
         * 判断是否成功
         */
        public boolean isSuccess() {
            return error == null;
        }
        
        /**
         * 转换为指定类型的业务对象
         */
        public T toBusinessObject(Class<T> clazz) {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.convertValue(businessData, clazz);
        }
    }
    
    /**
     * 错误信息
     */
    @Data
    @Schema(description = "错误信息")
    public static class ErrorInfo {
        
        @Schema(description = "错误码")
        @JsonProperty("Code")
        private String code;
        
        @Schema(description = "错误消息")
        @JsonProperty("Message")
        private String message;
    }
    
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return response != null && response.isSuccess();
    }
    
    /**
     * 获取业务数据
     */
    public T getData(Class<T> clazz) {
        if (response == null) {
            return null;
        }
        return response.toBusinessObject(clazz);
    }
    
    /**
     * 获取错误信息
     */
    public String getErrorMessage() {
        if (response != null && response.getError() != null) {
            return response.getError().getMessage();
        }
        return null;
    }
    
    /**
     * 获取错误码
     */
    public String getErrorCode() {
        if (response != null && response.getError() != null) {
            return response.getError().getCode();
        }
        return null;
    }
    
    /**
     * 获取请求ID
     */
    public String getRequestId() {
        return response != null ? response.getRequestId() : null;
    }
}

