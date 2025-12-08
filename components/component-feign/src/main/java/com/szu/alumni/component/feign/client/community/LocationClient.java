package com.szu.alumni.component.feign.client.community;

import com.szu.alumni.component.common.dto.location.request.LocationUpdateRequest;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.framework.auth.annotation.RequireLogin;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/8 22:02
 */
@FeignClient(
        name = "alumni-community",
        path = "/community/location",
        contextId = "locationClient"
)
public interface LocationClient {

    /**
     * 更新用户位置
     *
     * @param request 位置更新请求
     * @return 操作结果
     */
    @PutMapping("/update")
    Result<Void> updateLocation(@Valid @RequestBody LocationUpdateRequest request);

    /**
     * 获取我的位置信息
     *
     * @return 位置信息
     */
    @GetMapping("/my")
    Result<AlumniLocationResponse> getMyLocation();

}
