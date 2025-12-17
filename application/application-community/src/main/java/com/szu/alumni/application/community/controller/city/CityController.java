package com.szu.alumni.application.community.controller.city;

import com.szu.alumni.application.community.service.city.CityService;
import com.szu.alumni.component.common.dto.city.request.CityImportRequest;
import com.szu.alumni.component.common.dto.city.response.CityResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地区城市控制器
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/city")
@RequiredArgsConstructor
@Tag(name = "地区城市管理", description = "地区城市相关接口")
public class CityController {
    
    private final CityService cityService;
    
    /**
     * 批量导入地区城市数据
     * 将2025年中国行政区划JSON数据批量导入到数据库
     * 
     * @param cities 地区城市列表（JSON格式，省级数据）
     * @return 导入数量
     */
    @PostMapping("/import")
    @Operation(summary = "批量导入地区城市", description = "将中国行政区划JSON数据批量导入到数据库，会清空现有数据")
    public Result<Integer> importCities(@RequestBody List<CityImportRequest> cities) {
        log.info("开始导入地区城市数据，省级数量：{}", cities.size());

        return Result.fail("接口已关闭！");
//        Integer count = cityService.importCities(cities);
//
//        log.info("地区城市数据导入完成，共导入：{} 条", count);
//        return Result.success(count);
    }

    /**
     * 分级查询地区
     * 根据父级代码查询下一级地区列表
     * 
     * @param parentCode 父级地区代码，为空时查询省级地区
     * @return 下一级地区列表
     */
    @GetMapping("/children")
    @Operation(summary = "分级查询地区", description = "根据父级代码查询下一级地区，不传或传空查询省级地区")
    public Result<List<CityResponse>> getChildren(
            @Parameter(description = "父级地区代码，不传或传空查询省级地区") 
            @RequestParam(required = false) String parentCode) {
        log.debug("查询下一级地区：parentCode={}", parentCode);
        
        List<CityResponse> cities = cityService.getChildrenByParentCode(parentCode);
        
        log.debug("查询到 {} 条下一级地区", cities.size());
        return Result.success(cities);
    }
    
    /**
     * 关键字搜索地区
     * 根据关键词模糊匹配地区名称或代码
     * 
     * @param keyword 搜索关键词
     * @return 匹配的地区列表
     */
    @GetMapping("/search")
    @Operation(summary = "搜索地区", description = "根据关键词模糊查询地区名称或代码")
    public Result<List<CityResponse>> searchCities(
            @Parameter(description = "搜索关键词") 
            @RequestParam String keyword) {
        log.debug("搜索地区：keyword={}", keyword);
        
        List<CityResponse> cities = cityService.searchCities(keyword);
        
        return Result.success(cities);
    }
}

