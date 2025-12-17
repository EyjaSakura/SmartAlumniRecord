package com.szu.alumni.application.community.service.industry;

import com.szu.alumni.component.common.dto.industry.request.IndustryImportRequest;
import com.szu.alumni.component.common.dto.industry.response.IndustryResponse;

import java.util.List;

/**
 * 行业分类服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface IndustryService {
    
    /**
     * 批量导入行业分类数据
     * 
     * @param industries 行业分类列表
     * @return 导入数量
     */
    Integer importIndustries(List<IndustryImportRequest> industries);

    
    /**
     * 关键字搜索行业
     * 
     * @param keyword 关键词
     * @return 行业列表
     */
    List<IndustryResponse> searchIndustries(String keyword);
    
    /**
     * 根据父级代码查询下一级行业
     * 
     * @param parentCode 父级代码，为空时查询顶级行业
     * @return 下一级行业列表
     */
    List<IndustryResponse> getChildrenByParentCode(String parentCode);
}

