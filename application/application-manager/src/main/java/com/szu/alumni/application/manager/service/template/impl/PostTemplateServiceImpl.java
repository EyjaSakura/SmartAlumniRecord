package com.szu.alumni.application.manager.service.template.impl;

import com.szu.alumni.application.manager.service.template.PostTemplateService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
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
    private final RedisClient redisClient;

    // ================== 模板配置管理 ==================

    @Override
    public List<TemplateListResponse> getTemplateList() {
        // 调用DAO查询所有模板，按排序号排序
        List<PostTemplateConfigEntity> templates = postTemplateConfigDao.listAllOrderBySortOrder();

        // 转换为响应对象
        return templates.stream().map(TemplateListResponse::from).toList();
    }

    @Override
    public List<TemplateListResponse> getEnabledTemplateList() {
        // 调用DAO查询启用的模板，按排序号排序
        List<PostTemplateConfigEntity> templates = postTemplateConfigDao.listEnabledOrderBySortOrder();

        // 转换为响应对象
        return templates.stream().map(TemplateListResponse::from).toList();
    }

    @Override
    public TemplateConfigResponse getTemplateDetail(String templateCode) {
        // 调用DAO查询模板配置
        PostTemplateConfigEntity template = postTemplateConfigDao.getByTemplateCode(templateCode);
        AssertUtil.notNull(template, ResultCode.TEMPLATE_NOT_FOUND);

        // 调用DAO查询模板字段
        List<PostTemplateFieldEntity> fields = postTemplateFieldDao.listByTemplateCodeOrderBySortOrder(templateCode);

        // 收集所有需要选项的字段的 optionGroup（避免N+1查询）
        // 字段编码与选项组名称精确对应
        List<String> optionGroups = fields.stream()
                .filter(field -> field.getFieldType() != null && field.getFieldType().needOptions())
                .map(PostTemplateFieldEntity::getFieldCode)
                .distinct()
                .toList();

        // 批量查询所有选项
        Map<String, List<FieldOptionResponse>> optionsMap = batchLoadOptions(optionGroups);

        // 转换字段信息（从 Map 中获取选项，避免重复查询）
        List<TemplateFieldResponse> fieldResponses = fields.stream()
                .map(field -> convertToFieldResponse(field, optionsMap))
                .toList();
        
        // 转换为响应对象（包含字段列表）
        return TemplateConfigResponse.from(template, fieldResponses);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplate(TemplateConfigRequest request) {
        // 调用DAO检查模板编码是否已存在
        boolean exists = postTemplateConfigDao.existsByTemplateCode(request.getTemplateCode());
        AssertUtil.isFalse(exists, ResultCode.TEMPLATE_CODE_EXISTS);

        // 创建模板实体
        PostTemplateConfigEntity template = PostTemplateConfigEntity.from(request);
        
        // 保存到数据库
        boolean saved = postTemplateConfigDao.save(template);
        AssertUtil.isTrue(saved, ResultCode.TEMPLATE_CREATE_ERROR);

        // 记录日志
        log.info("创建模板成功：templateCode={}, templateName={}", template.getTemplateCode(), template.getTemplateName());

        return template.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(Long id, TemplateConfigRequest request) {
        // 调用DAO查询模板是否存在
        PostTemplateConfigEntity template = postTemplateConfigDao.getById(id);
        AssertUtil.notNull(template, ResultCode.TEMPLATE_NOT_FOUND);

        // 保存旧的模板编码，用于删除缓存
        String oldTemplateCode = template.getTemplateCode();

        // 如果修改了模板编码，调用DAO检查新编码是否已存在
        if (!oldTemplateCode.equals(request.getTemplateCode())) {
            boolean exists = postTemplateConfigDao.existsByTemplateCodeExcludeId(request.getTemplateCode(), id);
            AssertUtil.isTrue(!exists, ResultCode.TEMPLATE_CODE_EXISTS);
        }

        // 更新模板信息
        PostTemplateConfigEntity entity = PostTemplateConfigEntity.from(request);
        entity.setId(id);
        boolean updated = postTemplateConfigDao.updateById(entity);
        AssertUtil.isTrue(updated, ResultCode.TEMPLATE_UPDATE_ERROR);

        // 删除缓存（删除旧的和新的模板编码对应的缓存）
        redisClient.delete(CacheConstants.getTemplateDetailCacheKey(oldTemplateCode));
        if (!oldTemplateCode.equals(request.getTemplateCode())) {
            redisClient.delete(CacheConstants.getTemplateDetailCacheKey(request.getTemplateCode()));
        }
        log.info("已删除模板缓存：oldTemplateCode={}, newTemplateCode={}", oldTemplateCode, request.getTemplateCode());

        // 记录日志
        log.info("更新模板成功：id={}, templateCode={}", id, template.getTemplateCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        // 调用DAO查询模板是否存在
        PostTemplateConfigEntity template = postTemplateConfigDao.getById(id);
        AssertUtil.notNull(template, ResultCode.TEMPLATE_NOT_FOUND);

        // 保存模板编码，用于删除缓存
        String templateCode = template.getTemplateCode();

        // 级联删除：先查询模板下的所有字段编码
        List<String> fieldCodes = postTemplateFieldDao.listFieldCodesByTemplateCode(templateCode);

        // 删除字段对应的所有选项（字段编码与选项组精确对应）
        if (!fieldCodes.isEmpty()) {
            postTemplateFieldOptionDao.deleteByOptionGroups(fieldCodes);
            log.info("级联删除字段选项：templateCode={}, optionGroups={}", templateCode, fieldCodes);
        }

        // 删除模板下的所有字段
        postTemplateFieldDao.deleteByTemplateCode(templateCode);
        log.info("级联删除模板字段：templateCode={}", templateCode);

        // 删除模板
        boolean removed = postTemplateConfigDao.removeById(id);
        AssertUtil.isTrue(removed, ResultCode.TEMPLATE_DELETE_ERROR);

        // 删除缓存
        redisClient.delete(CacheConstants.getTemplateDetailCacheKey(templateCode));
        log.info("已删除模板缓存：templateCode={}", templateCode);

        // 记录日志
        log.info("删除模板成功：id={}, templateCode={}", id, templateCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTemplateStatus(Long id, Boolean enabled) {
        // 查询模板是否存在
        PostTemplateConfigEntity template = postTemplateConfigDao.getById(id);
        AssertUtil.notNull(template, ResultCode.TEMPLATE_NOT_FOUND);

        // 保存模板编码，用于删除缓存
        String templateCode = template.getTemplateCode();

        // 更新启用状态
        template.setIsEnabled(enabled);
        boolean updated = postTemplateConfigDao.updateById(template);
        AssertUtil.isTrue(updated, ResultCode.TEMPLATE_STATUS_UPDATE_ERROR);

        // 删除缓存
        redisClient.delete(CacheConstants.getTemplateDetailCacheKey(templateCode));
        log.info("已删除模板缓存：templateCode={}", templateCode);

        // 记录日志
        log.info("模板状态变更成功：id={}, templateCode={}, enabled={}", id, templateCode, enabled);
    }

    // ================== 模板字段管理 ==================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplateField(TemplateFieldRequest request) {
        // 检查模板是否存在
        boolean existsByTemplateCode = postTemplateConfigDao.existsByTemplateCode(request.getTemplateCode());
        AssertUtil.isTrue(existsByTemplateCode, ResultCode.TEMPLATE_NOT_FOUND);

        // 调用DAO检查字段编码是否已存在
        boolean exists = postTemplateFieldDao.existsByTemplateCodeAndFieldCode(
                request.getTemplateCode(), request.getFieldCode());
        AssertUtil.isFalse(exists, ResultCode.TEMPLATE_FIELD_CODE_EXISTS);

        // 创建字段实体
        PostTemplateFieldEntity field = PostTemplateFieldEntity.from(request);
        
        // 保存到数据库
        boolean saved = postTemplateFieldDao.save(field);
        AssertUtil.isTrue(saved, ResultCode.TEMPLATE_FIELD_CREATE_ERROR);

        // 删除模板缓存
        redisClient.delete(CacheConstants.getTemplateDetailCacheKey(request.getTemplateCode()));
        log.info("已删除模板缓存：templateCode={}", request.getTemplateCode());

        // 记录日志
        log.info("创建字段成功：templateCode={}, fieldCode={}", field.getTemplateCode(), field.getFieldCode());

        return field.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplateField(Long id, TemplateFieldRequest request) {
        // 调用DAO查询字段是否存在
        PostTemplateFieldEntity field = postTemplateFieldDao.getById(id);
        AssertUtil.notNull(field, ResultCode.TEMPLATE_FIELD_NOT_FOUND);

        // 保存旧的模板编码，用于删除缓存
        String oldTemplateCode = field.getTemplateCode();

        // 检查模板是否存在
        boolean existsByTemplateCode = postTemplateConfigDao.existsByTemplateCode(request.getTemplateCode());
        AssertUtil.isTrue(existsByTemplateCode, ResultCode.TEMPLATE_NOT_FOUND);

        // 如果修改了字段编码，调用DAO检查新编码是否已存在
        if (!field.getFieldCode().equals(request.getFieldCode())) {
            boolean exists = postTemplateFieldDao.existsByTemplateCodeAndFieldCodeExcludeId(
                    request.getTemplateCode(), request.getFieldCode(), id);
            AssertUtil.isFalse(exists, ResultCode.TEMPLATE_FIELD_CODE_EXISTS);
        }

        // 更新字段信息
        PostTemplateFieldEntity entity = PostTemplateFieldEntity.from(request);
        entity.setId(id);
        boolean updated = postTemplateFieldDao.updateById(entity);
        AssertUtil.isTrue(updated, ResultCode.TEMPLATE_FIELD_UPDATE_ERROR);

        // 删除缓存（删除旧的和新的模板编码对应的缓存）
        redisClient.delete(CacheConstants.getTemplateDetailCacheKey(oldTemplateCode));
        if (!oldTemplateCode.equals(request.getTemplateCode())) {
            redisClient.delete(CacheConstants.getTemplateDetailCacheKey(request.getTemplateCode()));
        }
        log.info("已删除模板缓存：oldTemplateCode={}, newTemplateCode={}", oldTemplateCode, request.getTemplateCode());

        // 记录日志
        log.info("更新字段成功：id={}, fieldCode={}", id, field.getFieldCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplateField(Long id) {
        // 调用DAO查询字段是否存在
        PostTemplateFieldEntity field = postTemplateFieldDao.getById(id);
        AssertUtil.notNull(field, ResultCode.TEMPLATE_FIELD_NOT_FOUND);

        // 保存模板编码，用于删除缓存
        String templateCode = field.getTemplateCode();

        // 如果是SELECT类型字段，级联删除对应的选项（字段编码与选项组精确对应）
        if (field.getFieldType() != null && field.getFieldType().needOptions()) {
            postTemplateFieldOptionDao.deleteByOptionGroup(field.getFieldCode());
            log.info("级联删除字段选项：fieldCode={}, optionGroup={}", field.getFieldCode(), field.getFieldCode());
        }

        // 删除字段
        boolean removed = postTemplateFieldDao.removeById(id);
        AssertUtil.isTrue(removed, ResultCode.TEMPLATE_FIELD_DELETE_ERROR);

        // 删除模板缓存
        redisClient.delete(CacheConstants.getTemplateDetailCacheKey(templateCode));
        log.info("已删除模板缓存：templateCode={}", templateCode);

        // 记录日志
        log.info("删除字段成功：id={}, fieldCode={}", id, field.getFieldCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTemplateFieldStatus(Long id, Boolean enabled) {
        // 调用DAO查询字段是否存在
        PostTemplateFieldEntity field = postTemplateFieldDao.getById(id);
        AssertUtil.notNull(field, ResultCode.TEMPLATE_FIELD_NOT_FOUND);

        // 保存模板编码，用于删除缓存
        String templateCode = field.getTemplateCode();

        // 更新启用状态
        field.setIsEnabled(enabled);
        boolean updated = postTemplateFieldDao.updateById(field);
        AssertUtil.isTrue(updated, ResultCode.TEMPLATE_FIELD_STATUS_UPDATE_ERROR);

        // 删除模板缓存
        redisClient.delete(CacheConstants.getTemplateDetailCacheKey(templateCode));
        log.info("已删除模板缓存：templateCode={}", templateCode);

        // 记录日志
        log.info("字段状态变更成功：id={}, fieldCode={}, enabled={}", id, field.getFieldCode(), enabled);
    }

    // ================== 字段选项管理 ==================

    @Override
    public List<FieldOptionResponse> getFieldOptions(String optionGroup) {
        // 调用DAO查询选项列表，按排序号排序
        List<PostTemplateFieldOptionEntity> options = postTemplateFieldOptionDao
                .listEnabledByOptionGroupOrderBySortOrder(optionGroup);

        // 转换为响应对象
        return options.stream()
                .map(FieldOptionResponse::from)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFieldOption(TemplateFieldOptionRequest request) {
        // 调用DAO检查选项值是否已存在
        boolean exists = postTemplateFieldOptionDao.existsByOptionGroupAndValue(
                request.getOptionGroup(), request.getOptionValue());
        AssertUtil.isFalse(exists, ResultCode.TEMPLATE_OPTION_VALUE_EXISTS);

        // 创建选项实体
        PostTemplateFieldOptionEntity option = PostTemplateFieldOptionEntity.from(request);
        
        // 保存到数据库
        boolean saved = postTemplateFieldOptionDao.save(option);
        AssertUtil.isTrue(saved, ResultCode.TEMPLATE_OPTION_CREATE_ERROR);

        // 删除模板缓存（通过 optionGroup 即字段编码查询字段获取 templateCode）
        deleteTemplateCacheByFieldCode(request.getOptionGroup());

        // 记录日志
        log.info("创建选项成功：optionGroup={}, optionValue={}", option.getOptionGroup(), option.getOptionValue());

        return option.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFieldOption(Long id, TemplateFieldOptionRequest request) {
        // 调用DAO查询选项是否存在
        PostTemplateFieldOptionEntity option = postTemplateFieldOptionDao.getById(id);
        AssertUtil.notNull(option, ResultCode.TEMPLATE_OPTION_NOT_FOUND);

        // 保存旧的 optionGroup，用于删除缓存
        String oldOptionGroup = option.getOptionGroup();

        // 如果修改了选项值，调用DAO检查新值是否已存在
        if (!option.getOptionValue().equals(request.getOptionValue())) {
            boolean exists = postTemplateFieldOptionDao.existsByOptionGroupAndValueExcludeId(
                    request.getOptionGroup(), request.getOptionValue(), id);
            AssertUtil.isFalse(exists, ResultCode.TEMPLATE_OPTION_VALUE_EXISTS);
        }

        // 更新选项信息
        PostTemplateFieldOptionEntity entity = PostTemplateFieldOptionEntity.from(request);
        entity.setId(id);
        boolean updated = postTemplateFieldOptionDao.updateById(entity);
        AssertUtil.isTrue(updated, ResultCode.TEMPLATE_OPTION_UPDATE_ERROR);

        // 删除模板缓存（删除旧的和新的 optionGroup 对应的模板缓存）
        deleteTemplateCacheByFieldCode(oldOptionGroup);
        if (!oldOptionGroup.equals(request.getOptionGroup())) {
            deleteTemplateCacheByFieldCode(request.getOptionGroup());
        }

        // 记录日志
        log.info("更新选项成功：id={}, optionValue={}", id, option.getOptionValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFieldOption(Long id) {
        // 调用DAO查询选项是否存在
        PostTemplateFieldOptionEntity option = postTemplateFieldOptionDao.getById(id);
        AssertUtil.notNull(option, ResultCode.TEMPLATE_OPTION_NOT_FOUND);

        // 保存 optionGroup，用于删除缓存
        String optionGroup = option.getOptionGroup();

        // 删除选项
        boolean removed = postTemplateFieldOptionDao.removeById(id);
        AssertUtil.isTrue(removed, ResultCode.TEMPLATE_OPTION_DELETE_ERROR);

        // 删除模板缓存
        deleteTemplateCacheByFieldCode(optionGroup);

        // 记录日志
        log.info("删除选项成功：id={}, optionValue={}", id, option.getOptionValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleFieldOptionStatus(Long id, Boolean enabled) {
        // 调用DAO查询选项是否存在
        PostTemplateFieldOptionEntity option = postTemplateFieldOptionDao.getById(id);
        AssertUtil.notNull(option, ResultCode.TEMPLATE_OPTION_NOT_FOUND);

        // 保存 optionGroup，用于删除缓存
        String optionGroup = option.getOptionGroup();

        // 更新启用状态
        option.setIsEnabled(enabled);
        boolean updated = postTemplateFieldOptionDao.updateById(option);
        AssertUtil.isTrue(updated, ResultCode.TEMPLATE_OPTION_STATUS_UPDATE_ERROR);

        // 删除模板缓存
        deleteTemplateCacheByFieldCode(optionGroup);

        // 记录日志
        log.info("选项状态变更成功：id={}, optionValue={}, enabled={}", id, option.getOptionValue(), enabled);
    }

    // ================== 私有方法 ==================

    /**
     * 通过字段编码删除模板缓存
     * 因为字段编码可能在不同模板中重复（不是全局唯一），
     * 所以这里采用删除所有模板详情缓存的策略
     * 
     * @param fieldCode 字段编码（对应 optionGroup）
     */
    private void deleteTemplateCacheByFieldCode(String fieldCode) {
        // 由于字段编码可能在不同模板中重复，无法精确定位到具体模板
        // 考虑到选项修改频率不高，这里删除所有模板详情缓存
        Long deletedCount = redisClient.deleteByPrefix(CacheConstants.TEMPLATE_DETAIL_PREFIX);
        log.info("字段选项修改，已删除所有模板详情缓存：fieldCode={}, deletedCount={}", fieldCode, deletedCount);
    }

    /**
     * 批量加载选项（避免N+1查询）
     * 
     * @param optionGroups 选项分组列表
     * @return 选项分组 -> 选项列表的映射
     */
    private Map<String, List<FieldOptionResponse>> batchLoadOptions(List<String> optionGroups) {
        if (optionGroups.isEmpty()) {
            return Map.of();
        }

        // 批量查询所有选项
        List<PostTemplateFieldOptionEntity> allOptions = postTemplateFieldOptionDao
                .listEnabledByOptionGroupsOrderBySortOrder(optionGroups);

        // 按 optionGroup 分组，并转换为响应对象
        return allOptions.stream()
                .collect(Collectors.groupingBy(
                        PostTemplateFieldOptionEntity::getOptionGroup,
                        Collectors.mapping(
                                FieldOptionResponse::from,
                                Collectors.toList()
                        )
                ));
    }

    /**
     * 转换为字段响应（从 Map 中获取选项）
     * 
     * @param entity 字段实体
     * @param optionsMap 选项映射表
     * @return 字段响应
     */
    private TemplateFieldResponse convertToFieldResponse(PostTemplateFieldEntity entity, 
                                                         Map<String, List<FieldOptionResponse>> optionsMap) {
        // 判断字段类型是否需要选项
        boolean needOptions = entity.getFieldType() != null && entity.getFieldType().needOptions();

        if (needOptions) {
            // 字段编码与选项组名称精确对应，直接使用字段编码作为选项组名称
            List<FieldOptionResponse> options = optionsMap.getOrDefault(entity.getFieldCode(), List.of());
            
            // 返回包含选项的响应
            return TemplateFieldResponse.from(entity, options);
        }

        // 不需要选项，直接转换
        return TemplateFieldResponse.from(entity);
    }
}
