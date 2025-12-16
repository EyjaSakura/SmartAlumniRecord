package com.szu.alumni.application.community.controller.industry;

import com.szu.alumni.application.community.service.industry.IndustryService;
import com.szu.alumni.component.common.dto.industry.request.IndustryImportRequest;
import com.szu.alumni.component.common.dto.industry.response.IndustryResponse;
import com.szu.alumni.component.common.dto.industry.response.IndustryTreeResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 行业分类控制器
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/industry")
@RequiredArgsConstructor
@Tag(name = "行业分类管理", description = "行业分类相关接口")
public class IndustryController {
    
    private final IndustryService industryService;
    
    /**
     * 批量导入行业分类数据
     * 将国民经济行业分类JSON数据批量导入到数据库
     * 
     * @param industries 行业分类列表（JSON格式）
     * @return 导入数量
     */
    @PostMapping("/import")
    @Operation(summary = "批量导入行业分类", description = "将国民经济行业分类JSON数据批量导入到数据库，会清空现有数据")
    public Result<Integer> importIndustries(@RequestBody List<IndustryImportRequest> industries) {
        log.info("开始导入行业分类数据，顶级分类数量：{}", industries.size());
        
        Integer count = industryService.importIndustries(industries);
        
        log.info("行业分类数据导入完成，共导入：{} 条", count);
        return Result.success(count);
    }
    
    /**
     * 查询所有行业分类（树形结构）
     * 返回完整的行业分类树，包含所有层级
     * 
     * @return 行业分类树
     */
    @GetMapping("/tree")
    @Operation(summary = "查询行业分类树", description = "查询所有行业分类，以树形结构返回")
    public Result<List<IndustryTreeResponse>> getIndustryTree() {
        log.debug("查询行业分类树");
        
        List<IndustryTreeResponse> tree = industryService.getIndustryTree();
        
        return Result.success(tree);
    }
    
    /**
     * 关键字搜索行业
     * 根据关键词模糊匹配行业名称或代码
     * 
     * @param keyword 搜索关键词
     * @return 匹配的行业列表
     */
    @GetMapping("/search")
    @Operation(summary = "搜索行业", description = "根据关键词模糊查询行业名称或代码")
    public Result<List<IndustryResponse>> searchIndustries(
            @Parameter(description = "搜索关键词") 
            @RequestParam String keyword) {
        log.debug("搜索行业：keyword={}", keyword);
        
        List<IndustryResponse> industries = industryService.searchIndustries(keyword);
        
        return Result.success(industries);
    }
}

