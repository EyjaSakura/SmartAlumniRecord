package com.szu.alumni.application.manager.service.template;

import com.szu.alumni.component.common.dto.post.request.TemplateConfigRequest;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldOptionRequest;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldRequest;
import com.szu.alumni.component.common.dto.post.response.FieldOptionResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateConfigResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateListResponse;

import java.util.List;

/**
 * 帖子模板服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostTemplateService {

    // ================== 模板配置管理 ==================

    /**
     * 获取所有模板列表
     * 
     * @return 模板列表
     */
    List<TemplateListResponse> getTemplateList();

    /**
     * 获取启用的模板列表（前端发帖使用）
     * 
     * @return 启用的模板列表
     */
    List<TemplateListResponse> getEnabledTemplateList();

    /**
     * 获取模板详情（包含字段配置）
     * 
     * @param templateCode 模板编码
     * @return 模板配置详情
     */
    TemplateConfigResponse getTemplateDetail(String templateCode);

    /**
     * 创建模板
     * 
     * @param request 模板配置请求
     * @return 模板ID
     */
    Long createTemplate(TemplateConfigRequest request);

    /**
     * 更新模板
     * 
     * @param id 模板ID
     * @param request 模板配置请求
     */
    void updateTemplate(Long id, TemplateConfigRequest request);

    /**
     * 删除模板
     * 
     * @param id 模板ID
     */
    void deleteTemplate(Long id);

    /**
     * 启用/禁用模板
     * 
     * @param id 模板ID
     * @param enabled 是否启用
     */
    void toggleTemplateStatus(Long id, Boolean enabled);

    // ================== 模板字段管理 ==================

    /**
     * 创建模板字段
     * 
     * @param request 字段请求
     * @return 字段ID
     */
    Long createTemplateField(TemplateFieldRequest request);

    /**
     * 更新模板字段
     * 
     * @param id 字段ID
     * @param request 字段请求
     */
    void updateTemplateField(Long id, TemplateFieldRequest request);

    /**
     * 删除模板字段
     * 
     * @param id 字段ID
     */
    void deleteTemplateField(Long id);

    /**
     * 启用/禁用模板字段
     * 
     * @param id 字段ID
     * @param enabled 是否启用
     */
    void toggleTemplateFieldStatus(Long id, Boolean enabled);

    // ================== 字段选项管理 ==================

    /**
     * 获取选项组的所有选项
     * 
     * @param optionGroup 选项分组
     * @return 选项列表
     */
    List<FieldOptionResponse> getFieldOptions(String optionGroup);

    /**
     * 创建字段选项
     * 
     * @param request 选项请求
     * @return 选项ID
     */
    Long createFieldOption(TemplateFieldOptionRequest request);

    /**
     * 更新字段选项
     * 
     * @param id 选项ID
     * @param request 选项请求
     */
    void updateFieldOption(Long id, TemplateFieldOptionRequest request);

    /**
     * 删除字段选项
     * 
     * @param id 选项ID
     */
    void deleteFieldOption(Long id);

    /**
     * 启用/禁用字段选项
     * 
     * @param id 选项ID
     * @param enabled 是否启用
     */
    void toggleFieldOptionStatus(Long id, Boolean enabled);
}
