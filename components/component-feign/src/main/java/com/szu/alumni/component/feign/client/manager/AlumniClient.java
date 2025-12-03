package com.szu.alumni.component.feign.client.manager;

import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.framework.base.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 20:01
 */
@FeignClient(
        name = "alumni-manager",
        path = "/manager/alumni",
        contextId = "alumniClient"
)
public interface AlumniClient {

    /**
     * 根据id列表查询校友信息
     * @param ids id列表
     * @return  校友信息
     */
    @PostMapping("/list")
    public Result<List<AlumniPageResponse>> getAlumniListByIds(@RequestBody List<Long> ids);
}
