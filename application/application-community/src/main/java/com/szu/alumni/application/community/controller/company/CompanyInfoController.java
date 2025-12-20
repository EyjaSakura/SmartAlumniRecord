package com.szu.alumni.application.community.controller.company;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 16:58
 */


import com.szu.alumni.application.community.service.company.CompanyInfoService;
import com.szu.alumni.component.common.dto.company.request.CompanyInfoPageRequest;
import com.szu.alumni.component.common.dto.company.request.CreateCompanyInfoRequest;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 *  公司信息控制层
 *  用于公司名称字典匹配
 *  数据来源：初始化+用户提供
 */
@Slf4j
@RestController
@RequestMapping("/community/company-info")
@RequiredArgsConstructor
@Tag(name = "公司信息管理", description = "公司信息相关接口")
public class CompanyInfoController {
    private final CompanyInfoService companyInfoService;

    /**
     * 模糊匹配公司名称
     * @param request 搜索请求
     * @return 匹配的公司名称列表
     */
    @PostMapping ("/search")
    public Result<PageResult<String>> searchCompanyName(@RequestBody CompanyInfoPageRequest request) {
        return Result.success(companyInfoService.searchCompanyName(request));
    }

    /**
     * 添加公司信息
     * @param request 公司信息
     * @return 添加结果
     */
    @PostMapping()
    public Result<Boolean> addCompanyInfo(@RequestBody CreateCompanyInfoRequest request) {
        return Result.success(companyInfoService.addCompanyInfo(request));
    }
}
