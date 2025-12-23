package com.szu.alumni.application.community.service.company;

import com.szu.alumni.component.common.dto.company.request.CompanyInfoPageRequest;
import com.szu.alumni.component.common.dto.company.request.CreateCompanyInfoRequest;
import com.szu.alumni.component.common.dto.page.PageResult;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 17:00
 */
public interface CompanyInfoService {

    /**
     * 搜索公司名称
     * @param key 关键字
     * @return 公司名称列表
     */
    PageResult<String> searchCompanyName(CompanyInfoPageRequest key);

    /**
     * 创建公司信息
     * @param request 公司信息
     * @return 创建结果
     */
    Boolean addCompanyInfo(CreateCompanyInfoRequest request);
}
