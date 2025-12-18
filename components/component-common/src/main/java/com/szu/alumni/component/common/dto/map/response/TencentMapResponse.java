package com.szu.alumni.component.common.dto.map.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 腾讯地图API通用响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "腾讯地图API通用响应")
public class TencentMapResponse<T> {
    
    @Schema(description = "状态码，0表示成功")
    private Integer status;
    
    @Schema(description = "状态消息")
    private String message;
    
    @Schema(description = "请求唯一标识")
    @JsonProperty("request_id")
    private String requestId;
    
    @Schema(description = "行政区划数据版本")
    @JsonProperty("data_version")
    private Integer dataVersion;
    
    @Schema(description = "业务数据")
    private T result;
    
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return status != null && status == 0;
    }
}

