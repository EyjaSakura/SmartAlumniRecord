package com.szu.alumni.application.manager.controller.template;

import com.szu.alumni.application.manager.service.template.PostTemplateService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.post.request.TemplateConfigRequest;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldOptionRequest;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldRequest;
import com.szu.alumni.component.common.dto.post.response.FieldOptionResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateConfigResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateListResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帖子模板管理控制器
 * 提供模板配置、字段配置、选项配置的管理接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/manager/templates")
@RequiredArgsConstructor
@Tag(name = "帖子模板管理", description = "帖子模板配置管理接口")
@RequirePermission("template")
public class PostTemplateController {

    private final PostTemplateService postTemplateService;

    // ================== 模板配置管理 ==================

    /**
     * 获取所有模板列表（管理端使用）
     * 
     * @return 模板列表
     */
    @GetMapping
    @Operation(summary = "获取所有模板列表", description = "获取所有模板列表（包括已禁用的）")
    @RequirePermission("template:list")
    public Result<List<TemplateListResponse>> getTemplateList() {
        // 调用服务查询模板列表
        List<TemplateListResponse> result = postTemplateService.getTemplateList();
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 获取启用的模板列表（前端发帖使用）
     * 
     * @return 启用的模板列表
     */
    @GetMapping("/enabled")
    @Operation(summary = "获取启用的模板列表", description = "获取所有已启用的模板列表（前端发帖使用）")
    public Result<List<TemplateListResponse>> getEnabledTemplateList() {
        // 调用服务查询启用的模板列表
        List<TemplateListResponse> result = postTemplateService.getEnabledTemplateList();
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 获取模板详情（包含字段配置）
     * 
     * @param templateCode 模板编码
     * @return 模板配置详情
     */
    @GetMapping("/{templateCode}")
    @Operation(summary = "获取模板详情", description = "获取模板详情，包含字段配置和选项")
    public Result<TemplateConfigResponse> getTemplateDetail(
            @Parameter(description = "模板编码", required = true)
            @PathVariable String templateCode) {
        // 记录日志
        log.debug("查询模板详情：templateCode={}", templateCode);
        
        // 调用服务查询模板详情
        TemplateConfigResponse result = postTemplateService.getTemplateDetail(templateCode);
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 创建模板
     * 
     * @param request 模板配置请求
     * @return 模板ID
     */
    @PostMapping
    @Operation(summary = "创建模板", description = "创建新的帖子模板")
    @RequirePermission("template:create")
    public Result<Long> createTemplate(@Valid @RequestBody TemplateConfigRequest request) {
        // 记录日志
        log.info("创建模板：templateCode={}, templateName={}", request.getTemplateCode(), request.getTemplateName());
        
        // 调用服务创建模板
        Long templateId = postTemplateService.createTemplate(request);
        
        // 返回成功响应
        return Result.success("模板创建成功", templateId);
    }

    /**
     * 更新模板
     * 
     * @param id 模板ID
     * @param request 模板配置请求
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新模板", description = "更新模板配置信息")
    @RequirePermission("template:update")
    public Result<Void> updateTemplate(
            @Parameter(description = "模板ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody TemplateConfigRequest request) {
        // 记录日志
        log.info("更新模板：id={}, templateCode={}", id, request.getTemplateCode());
        
        // 调用服务更新模板
        postTemplateService.updateTemplate(id, request);
        
        // 返回成功响应
        return Result.success("模板更新成功");
    }

    /**
     * 删除模板
     * 
     * @param id 模板ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除模板", description = "删除模板配置")
    @RequirePermission("template:delete")
    public Result<Void> deleteTemplate(
            @Parameter(description = "模板ID", required = true)
            @PathVariable Long id) {
        // 记录日志
        log.info("删除模板：id={}", id);
        
        // 调用服务删除模板
        postTemplateService.deleteTemplate(id);
        
        // 返回成功响应
        return Result.success("模板删除成功");
    }

    /**
     * 启用/禁用模板
     * 
     * @param id 模板ID
     * @param enabled 是否启用
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "启用/禁用模板", description = "修改模板的启用状态")
    @RequirePermission("template:status")
    public Result<Void> toggleTemplateStatus(
            @Parameter(description = "模板ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "是否启用", required = true)
            @RequestParam Boolean enabled) {
        // 记录日志
        log.info("变更模板状态：id={}, enabled={}", id, enabled);
        
        // 调用服务变更状态
        postTemplateService.toggleTemplateStatus(id, enabled);
        
        // 返回成功响应
        return Result.success(enabled ? "模板已启用" : "模板已禁用");
    }

    // ================== 模板字段管理 ==================

    /**
     * 创建模板字段
     * 
     * @param request 字段请求
     * @return 字段ID
     */
    @PostMapping("/fields")
    @Operation(summary = "创建模板字段", description = "为模板创建新的字段配置")
    @RequirePermission("template:field:create")
    public Result<Long> createTemplateField(@Valid @RequestBody TemplateFieldRequest request) {
        // 记录日志
        log.info("创建模板字段：templateCode={}, fieldCode={}", request.getTemplateCode(), request.getFieldCode());
        
        // 调用服务创建字段
        Long fieldId = postTemplateService.createTemplateField(request);
        
        // 返回成功响应
        return Result.success("字段创建成功", fieldId);
    }

    /**
     * 更新模板字段
     * 
     * @param id 字段ID
     * @param request 字段请求
     * @return 操作结果
     */
    @PutMapping("/fields/{id}")
    @Operation(summary = "更新模板字段", description = "更新字段配置信息")
    @RequirePermission("template:field:update")
    public Result<Void> updateTemplateField(
            @Parameter(description = "字段ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody TemplateFieldRequest request) {
        // 记录日志
        log.info("更新模板字段：id={}, fieldCode={}", id, request.getFieldCode());
        
        // 调用服务更新字段
        postTemplateService.updateTemplateField(id, request);
        
        // 返回成功响应
        return Result.success("字段更新成功");
    }

    /**
     * 删除模板字段
     * 
     * @param id 字段ID
     * @return 操作结果
     */
    @DeleteMapping("/fields/{id}")
    @Operation(summary = "删除模板字段", description = "删除字段配置")
    @RequirePermission("template:field:delete")
    public Result<Void> deleteTemplateField(
            @Parameter(description = "字段ID", required = true)
            @PathVariable Long id) {
        // 记录日志
        log.info("删除模板字段：id={}", id);
        
        // 调用服务删除字段
        postTemplateService.deleteTemplateField(id);
        
        // 返回成功响应
        return Result.success("字段删除成功");
    }

    /**
     * 启用/禁用模板字段
     * 
     * @param id 字段ID
     * @param enabled 是否启用
     * @return 操作结果
     */
    @PutMapping("/fields/{id}/status")
    @Operation(summary = "启用/禁用模板字段", description = "修改字段的启用状态")
    @RequirePermission("template:field:status")
    public Result<Void> toggleTemplateFieldStatus(
            @Parameter(description = "字段ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "是否启用", required = true)
            @RequestParam Boolean enabled) {
        // 记录日志
        log.info("变更字段状态：id={}, enabled={}", id, enabled);
        
        // 调用服务变更状态
        postTemplateService.toggleTemplateFieldStatus(id, enabled);
        
        // 返回成功响应
        return Result.success(enabled ? "字段已启用" : "字段已禁用");
    }

    // ================== 字段选项管理 ==================

    /**
     * 获取选项组的所有选项
     * 
     * @param optionGroup 选项分组
     * @return 选项列表
     */
    @GetMapping("/options/{optionGroup}")
    @Operation(summary = "获取字段选项列表", description = "获取指定选项分组的所有选项")
    public Result<List<FieldOptionResponse>> getFieldOptions(
            @Parameter(description = "选项分组", required = true)
            @PathVariable String optionGroup) {
        // 记录日志
        log.debug("查询字段选项：optionGroup={}", optionGroup);
        
        // 调用服务查询选项列表
        List<FieldOptionResponse> result = postTemplateService.getFieldOptions(optionGroup);
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 创建字段选项
     * 
     * @param request 选项请求
     * @return 选项ID
     */
    @PostMapping("/options")
    @Operation(summary = "创建字段选项", description = "为字段创建新的选项")
    @RequirePermission("template:option:create")
    public Result<Long> createFieldOption(@Valid @RequestBody TemplateFieldOptionRequest request) {
        // 记录日志
        log.info("创建字段选项：optionGroup={}, optionValue={}", request.getOptionGroup(), request.getOptionValue());
        
        // 调用服务创建选项
        Long optionId = postTemplateService.createFieldOption(request);
        
        // 返回成功响应
        return Result.success("选项创建成功", optionId);
    }

    /**
     * 更新字段选项
     * 
     * @param id 选项ID
     * @param request 选项请求
     * @return 操作结果
     */
    @PutMapping("/options/{id}")
    @Operation(summary = "更新字段选项", description = "更新选项信息")
    @RequirePermission("template:option:update")
    public Result<Void> updateFieldOption(
            @Parameter(description = "选项ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody TemplateFieldOptionRequest request) {
        // 记录日志
        log.info("更新字段选项：id={}, optionValue={}", id, request.getOptionValue());
        
        // 调用服务更新选项
        postTemplateService.updateFieldOption(id, request);
        
        // 返回成功响应
        return Result.success("选项更新成功");
    }

    /**
     * 删除字段选项
     * 
     * @param id 选项ID
     * @return 操作结果
     */
    @DeleteMapping("/options/{id}")
    @Operation(summary = "删除字段选项", description = "删除选项")
    @RequirePermission("template:option:delete")
    public Result<Void> deleteFieldOption(
            @Parameter(description = "选项ID", required = true)
            @PathVariable Long id) {
        // 记录日志
        log.info("删除字段选项：id={}", id);
        
        // 调用服务删除选项
        postTemplateService.deleteFieldOption(id);
        
        // 返回成功响应
        return Result.success("选项删除成功");
    }

    /**
     * 启用/禁用字段选项
     * 
     * @param id 选项ID
     * @param enabled 是否启用
     * @return 操作结果
     */
    @PutMapping("/options/{id}/status")
    @Operation(summary = "启用/禁用字段选项", description = "修改选项的启用状态")
    @RequirePermission("template:option:status")
    public Result<Void> toggleFieldOptionStatus(
            @Parameter(description = "选项ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "是否启用", required = true)
            @RequestParam Boolean enabled) {
        // 记录日志
        log.info("变更选项状态：id={}, enabled={}", id, enabled);
        
        // 调用服务变更状态
        postTemplateService.toggleFieldOptionStatus(id, enabled);
        
        // 返回成功响应
        return Result.success(enabled ? "选项已启用" : "选项已禁用");
    }
}
