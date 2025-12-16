package com.szu.alumni.application.community.service.industry;

import com.szu.alumni.component.common.dto.industry.request.IndustryImportRequest;
import com.szu.alumni.component.common.dto.industry.response.IndustryResponse;
import com.szu.alumni.component.common.dto.industry.response.IndustryTreeResponse;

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
     * 查询所有行业分类（树形结构）
     * 
     * @return 行业分类树
     */
    List<IndustryTreeResponse> getIndustryTree();
    
    /**
     * 关键字搜索行业
     * 
     * @param keyword 关键词
     * @return 行业列表
     */
    List<IndustryResponse> searchIndustries(String keyword);
}

