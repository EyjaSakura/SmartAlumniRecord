package com.szu.alumni.component.feign.client.community;

import com.szu.alumni.component.common.dto.company.request.CreateCompanyInfoRequest;
import com.szu.alumni.framework.base.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 17:59
 */
@FeignClient(
        name = "alumni-community",
        path = "/community/company-info",
        contextId = "companyInfoClient"
)
public interface CompanyInfoClient {

    /**
     * 添加公司信息
     *
     * @param request 公司信息
     * @return 操作结果
     */
    @PostMapping()
    Result<Boolean> addCompanyInfo(@RequestBody CreateCompanyInfoRequest request);
}
