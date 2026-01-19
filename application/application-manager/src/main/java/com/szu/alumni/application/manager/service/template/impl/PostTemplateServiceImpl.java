package com.szu.alumni.application.manager.service.template.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.szu.alumni.application.manager.service.template.PostTemplateService;
import com.szu.alumni.component.common.dto.post.request.TemplateConfigRequest;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldOptionRequest;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldRequest;
import com.szu.alumni.component.common.dto.post.response.FieldOptionResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateConfigResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateFieldResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateListResponse;
import com.szu.alumni.component.common.entity.post.PostTemplateConfigEntity;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldEntity;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldOptionEntity;
import com.szu.alumni.component.repository.dao.post.PostTemplateConfigDao;
import com.szu.alumni.component.repository.dao.post.PostTemplateFieldDao;
import com.szu.alumni.component.repository.dao.post.PostTemplateFieldOptionDao;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import com.szu.alumni.framework.base.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 帖子模板服务实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostTemplateServiceImpl implements PostTemplateService {

    private final PostTemplateConfigDao postTemplateConfigDao;
    private final PostTemplateFieldDao postTemplateFieldDao;
    private final PostTemplateFieldOptionDao postTemplateFieldOptionDao;

    // ================== 模板配置管理 ==================

    @Override
    public List<TemplateListResponse> getTemplateList() {
        // 查询所有模板，按排序号排序
        List<PostTemplateConfigEntity> templates = postTemplateConfigDao.lambdaQuery()
                .orderByAsc(PostTemplateConfigEntity::getSortOrder)
                .list();

        // 转换为响应对象
        return templates.stream()
                .map(this::convertToListResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TemplateListResponse> getEnabledTemplateList() {
        // 查询启用的模板，按排序号排序
        List<PostTemplateConfigEntity> templates = postTemplateConfigDao.lambdaQuery()
                .eq(PostTemplateConfigEntity::getIsEnabled, true)
                .orderByAsc(PostTemplateConfigEntity::getSortOrder)
                .list();

        // 转换为响应对象
        return templates.stream()
                .map(this::convertToListResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TemplateConfigResponse getTemplateDetail(String templateCode) {
        // 查询模板配置
        PostTemplateConfigEntity template = postTemplateConfigDao.lambdaQuery()
                .eq(PostTemplateConfigEntity::getTemplateCode, templateCode)
                .one();
        AssertUtil.notNull(template, ResultCode.PARAM_ERROR, "模板不存在");

        // 查询模板字段
        List<PostTemplateFieldEntity> fields = postTemplateFieldDao.lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, templateCode)
                .orderByAsc(PostTemplateFieldEntity::getSortOrder)
                .list();

        // 转换为响应对象
        TemplateConfigResponse response = BeanUtil.copyProperties(template, TemplateConfigResponse.class);
        
        // 转换字段信息（包含选项）
        List<TemplateFieldResponse> fieldResponses = fields.stream()
                .map(this::convertToFieldResponse)
                .collect(Collectors.toList());
        
        response.setFields(fieldResponses);
        
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplate(TemplateConfigRequest request) {
        // 检查模板编码是否已存在
        Long count = postTemplateConfigDao.lambdaQuery()
                .eq(PostTemplateConfigEntity::getTemplateCode, request.getTemplateCode())
                .count();
        AssertUtil.isTrue(count == 0, ResultCode.PARAM_ERROR, "模板编码已存在");

        // 创建模板实体
        PostTemplateConfigEntity template = BeanUtil.copyProperties(request, PostTemplateConfigEntity.class);
        
        // 保存到数据库
        boolean saved = postTemplateConfigDao.save(template);
        AssertUtil.isTrue(saved, ResultCode.SYSTEM_ERROR, "模板创建失败");

        // 记录日志
        log.info("创建模板成功：templateCode={}, templateName={}", template.getTemplateCode(), template.getTemplateName());

        return template.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(Long id, TemplateConfigRequest request) {
        // 查询模板是否存在
        PostTemplateConfigEntity template = postTemplateConfigDao.getById(id);
        AssertUtil.notNull(template, ResultCode.PARAM_ERROR, "模板不存在");

        // 如果修改了模板编码，检查新编码是否已存在
        if (!template.getTemplateCode().equals(request.getTemplateCode())) {
            Long count = postTemplateConfigDao.lambdaQuery()
                    .eq(PostTemplateConfigEntity::getTemplateCode, request.getTemplateCode())
                    .ne(PostTemplateConfigEntity::getId, id)
                    .count();
            AssertUtil.isTrue(count == 0, ResultCode.PARAM_ERROR, "模板编码已存在");
        }

        // 更新模板信息
        BeanUtil.copyProperties(request, template, "id");
        boolean updated = postTemplateConfigDao.updateById(template);
        AssertUtil.isTrue(updated, ResultCode.SYSTEM_ERROR, "模板更新失败");

        // 记录日志
        log.info("更新模板成功：id={}, templateCode={}", id, template.getTemplateCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        // 查询模板是否存在
        PostTemplateConfigEntity template = postTemplateConfigDao.getById(id);
        AssertUtil.notNull(template, ResultCode.PARAM_ERROR, "模板不存在");

        // 检查是否有关联的字段
        Long fieldCount = postTemplateFieldDao.lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, template.getTemplateCode())
                .count();
        AssertUtil.isTrue(fieldCount == 0, ResultCode.PARAM_ERROR, "该模板下存在字段配置，无法删除");

        // 删除模板
        boolean removed = postTemplateConfigDao.removeById(id);
        AssertUtil.isTrue(removed, ResultCode.SYSTEM_ERROR, "模板删除失败");

        // 记录日志
        log.info("删除模板成功：id={}, templateCode={}", id, template.getTemplateCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTemplateStatus(Long id, Boolean enabled) {
        // 查询模板是否存在
        PostTemplateConfigEntity template = postTemplateConfigDao.getById(id);
        AssertUtil.notNull(template, ResultCode.PARAM_ERROR, "模板不存在");

        // 更新启用状态
        template.setIsEnabled(enabled);
        boolean updated = postTemplateConfigDao.updateById(template);
        AssertUtil.isTrue(updated, ResultCode.SYSTEM_ERROR, "状态更新失败");

        // 记录日志
        log.info("模板状态变更成功：id={}, templateCode={}, enabled={}", id, template.getTemplateCode(), enabled);
    }

    // ================== 模板字段管理 ==================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplateField(TemplateFieldRequest request) {
        // 检查字段编码是否已存在
        Long count = postTemplateFieldDao.lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, request.getTemplateCode())
                .eq(PostTemplateFieldEntity::getFieldCode, request.getFieldCode())
                .count();
        AssertUtil.isTrue(count == 0, ResultCode.PARAM_ERROR, "字段编码已存在");

        // 创建字段实体
        PostTemplateFieldEntity field = BeanUtil.copyProperties(request, PostTemplateFieldEntity.class);
        
        // 保存到数据库
        boolean saved = postTemplateFieldDao.save(field);
        AssertUtil.isTrue(saved, ResultCode.SYSTEM_ERROR, "字段创建失败");

        // 记录日志
        log.info("创建字段成功：templateCode={}, fieldCode={}", field.getTemplateCode(), field.getFieldCode());

        return field.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplateField(Long id, TemplateFieldRequest request) {
        // 查询字段是否存在
        PostTemplateFieldEntity field = postTemplateFieldDao.getById(id);
        AssertUtil.notNull(field, ResultCode.PARAM_ERROR, "字段不存在");

        // 如果修改了字段编码，检查新编码是否已存在
        if (!field.getFieldCode().equals(request.getFieldCode())) {
            Long count = postTemplateFieldDao.lambdaQuery()
                    .eq(PostTemplateFieldEntity::getTemplateCode, request.getTemplateCode())
                    .eq(PostTemplateFieldEntity::getFieldCode, request.getFieldCode())
                    .ne(PostTemplateFieldEntity::getId, id)
                    .count();
            AssertUtil.isTrue(count == 0, ResultCode.PARAM_ERROR, "字段编码已存在");
        }

        // 更新字段信息
        BeanUtil.copyProperties(request, field, "id");
        boolean updated = postTemplateFieldDao.updateById(field);
        AssertUtil.isTrue(updated, ResultCode.SYSTEM_ERROR, "字段更新失败");

        // 记录日志
        log.info("更新字段成功：id={}, fieldCode={}", id, field.getFieldCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplateField(Long id) {
        // 查询字段是否存在
        PostTemplateFieldEntity field = postTemplateFieldDao.getById(id);
        AssertUtil.notNull(field, ResultCode.PARAM_ERROR, "字段不存在");

        // 删除字段
        boolean removed = postTemplateFieldDao.removeById(id);
        AssertUtil.isTrue(removed, ResultCode.SYSTEM_ERROR, "字段删除失败");

        // 记录日志
        log.info("删除字段成功：id={}, fieldCode={}", id, field.getFieldCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTemplateFieldStatus(Long id, Boolean enabled) {
        // 查询字段是否存在
        PostTemplateFieldEntity field = postTemplateFieldDao.getById(id);
        AssertUtil.notNull(field, ResultCode.PARAM_ERROR, "字段不存在");

        // 更新启用状态
        field.setIsEnabled(enabled);
        boolean updated = postTemplateFieldDao.updateById(field);
        AssertUtil.isTrue(updated, ResultCode.SYSTEM_ERROR, "状态更新失败");

        // 记录日志
        log.info("字段状态变更成功：id={}, fieldCode={}, enabled={}", id, field.getFieldCode(), enabled);
    }

    // ================== 字段选项管理 ==================

    @Override
    public List<FieldOptionResponse> getFieldOptions(String optionGroup) {
        // 查询选项列表，按排序号排序
        List<PostTemplateFieldOptionEntity> options = postTemplateFieldOptionDao.lambdaQuery()
                .eq(PostTemplateFieldOptionEntity::getOptionGroup, optionGroup)
                .eq(PostTemplateFieldOptionEntity::getIsEnabled, true)
                .orderByAsc(PostTemplateFieldOptionEntity::getSortOrder)
                .list();

        // 转换为响应对象
        return options.stream()
                .map(this::convertToOptionResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFieldOption(TemplateFieldOptionRequest request) {
        // 检查选项值是否已存在
        Long count = postTemplateFieldOptionDao.lambdaQuery()
                .eq(PostTemplateFieldOptionEntity::getOptionGroup, request.getOptionGroup())
                .eq(PostTemplateFieldOptionEntity::getOptionValue, request.getOptionValue())
                .count();
        AssertUtil.isTrue(count == 0, ResultCode.PARAM_ERROR, "选项值已存在");

        // 创建选项实体
        PostTemplateFieldOptionEntity option = BeanUtil.copyProperties(request, PostTemplateFieldOptionEntity.class);
        
        // 保存到数据库
        boolean saved = postTemplateFieldOptionDao.save(option);
        AssertUtil.isTrue(saved, ResultCode.SYSTEM_ERROR, "选项创建失败");

        // 记录日志
        log.info("创建选项成功：optionGroup={}, optionValue={}", option.getOptionGroup(), option.getOptionValue());

        return option.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFieldOption(Long id, TemplateFieldOptionRequest request) {
        // 查询选项是否存在
        PostTemplateFieldOptionEntity option = postTemplateFieldOptionDao.getById(id);
        AssertUtil.notNull(option, ResultCode.PARAM_ERROR, "选项不存在");

        // 如果修改了选项值，检查新值是否已存在
        if (!option.getOptionValue().equals(request.getOptionValue())) {
            Long count = postTemplateFieldOptionDao.lambdaQuery()
                    .eq(PostTemplateFieldOptionEntity::getOptionGroup, request.getOptionGroup())
                    .eq(PostTemplateFieldOptionEntity::getOptionValue, request.getOptionValue())
                    .ne(PostTemplateFieldOptionEntity::getId, id)
                    .count();
            AssertUtil.isTrue(count == 0, ResultCode.PARAM_ERROR, "选项值已存在");
        }

        // 更新选项信息
        BeanUtil.copyProperties(request, option, "id");
        boolean updated = postTemplateFieldOptionDao.updateById(option);
        AssertUtil.isTrue(updated, ResultCode.SYSTEM_ERROR, "选项更新失败");

        // 记录日志
        log.info("更新选项成功：id={}, optionValue={}", id, option.getOptionValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFieldOption(Long id) {
        // 查询选项是否存在
        PostTemplateFieldOptionEntity option = postTemplateFieldOptionDao.getById(id);
        AssertUtil.notNull(option, ResultCode.PARAM_ERROR, "选项不存在");

        // 删除选项
        boolean removed = postTemplateFieldOptionDao.removeById(id);
        AssertUtil.isTrue(removed, ResultCode.SYSTEM_ERROR, "选项删除失败");

        // 记录日志
        log.info("删除选项成功：id={}, optionValue={}", id, option.getOptionValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleFieldOptionStatus(Long id, Boolean enabled) {
        // 查询选项是否存在
        PostTemplateFieldOptionEntity option = postTemplateFieldOptionDao.getById(id);
        AssertUtil.notNull(option, ResultCode.PARAM_ERROR, "选项不存在");

        // 更新启用状态
        option.setIsEnabled(enabled);
        boolean updated = postTemplateFieldOptionDao.updateById(option);
        AssertUtil.isTrue(updated, ResultCode.SYSTEM_ERROR, "状态更新失败");

        // 记录日志
        log.info("选项状态变更成功：id={}, optionValue={}, enabled={}", id, option.getOptionValue(), enabled);
    }

    // ================== 私有方法 ==================

    /**
     * 转换为模板列表响应
     * 
     * @param entity 模板实体
     * @return 列表响应
     */
    private TemplateListResponse convertToListResponse(PostTemplateConfigEntity entity) {
        return BeanUtil.copyProperties(entity, TemplateListResponse.class);
    }

    /**
     * 转换为字段响应（包含选项）
     * 
     * @param entity 字段实体
     * @return 字段响应
     */
    private TemplateFieldResponse convertToFieldResponse(PostTemplateFieldEntity entity) {
        TemplateFieldResponse response = BeanUtil.copyProperties(entity, TemplateFieldResponse.class);

        // 解析验证规则JSON
        if (entity.getValidationRule() != null) {
            try {
                Map<String, Object> ruleMap = JsonUtil.toMap(entity.getValidationRule());
                response.setValidationRule(ruleMap);

                // 如果验证规则中包含选项引用（ref:xxx），则查询选项列表
                Object optionsRef = ruleMap.get("options");
                if (optionsRef != null) {
                    String optionGroup = extractOptionGroup(optionsRef.toString());
                    if (optionGroup != null) {
                        // 查询选项列表
                        List<FieldOptionResponse> options = getFieldOptions(optionGroup);
                        response.setOptions(options);
                    }
                }
            } catch (Exception e) {
                log.warn("解析验证规则失败：fieldCode={}, validationRule={}", entity.getFieldCode(), entity.getValidationRule(), e);
            }
        }

        return response;
    }

    /**
     * 从选项引用中提取选项组名称
     * 例如：ref:marketType -> marketType
     * 
     * @param optionsRef 选项引用
     * @return 选项组名称
     */
    private String extractOptionGroup(String optionsRef) {
        if (optionsRef == null || !optionsRef.startsWith("ref:")) {
            return null;
        }
        return optionsRef.substring(4);
    }

    /**
     * 转换为选项响应
     * 
     * @param entity 选项实体
     * @return 选项响应
     */
    private FieldOptionResponse convertToOptionResponse(PostTemplateFieldOptionEntity entity) {
        return FieldOptionResponse.builder()
                .id(entity.getId())
                .value(entity.getOptionValue())
                .label(entity.getOptionLabel())
                .icon(entity.getOptionIcon())
                .sortOrder(entity.getSortOrder())
                .isEnabled(entity.getIsEnabled())
                .build();
    }
}
