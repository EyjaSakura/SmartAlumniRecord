package com.szu.alumni.application.community.service.industry.impl;

import com.szu.alumni.application.community.service.industry.IndustryService;
import com.szu.alumni.component.common.dto.industry.request.IndustryImportRequest;
import com.szu.alumni.component.common.dto.industry.response.IndustryResponse;
import com.szu.alumni.component.common.entity.company.IndustryEntity;
import com.szu.alumni.component.repository.dao.company.IndustryDao;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 行业分类服务实现
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndustryServiceImpl implements IndustryService {
    
    private final IndustryDao industryDao;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer importIndustries(List<IndustryImportRequest> industries) {
        if (CollectionUtils.isEmpty(industries)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "导入数据不能为空");
        }
        
        // 清空现有数据
        industryDao.truncate();
        log.info("已清空现有行业数据");
        
        // 收集所有要插入的实体
        List<IndustryEntity> allEntities = new ArrayList<>();
        int sortOrder = 0;
        
        for (IndustryImportRequest industry : industries) {
            collectEntitiesRecursive(industry, null, 1, "", sortOrder++, allEntities);
        }
        
        // 批量插入
        boolean success = industryDao.batchInsert(allEntities);
        AssertUtil.isTrue(success, "行业数据批量插入失败");

        log.info("成功导入 {} 条行业分类数据", allEntities.size());
        return allEntities.size();
    }

    @Override
    public List<IndustryResponse> searchIndustries(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return new ArrayList<>();
        }
        // 搜索
        List<IndustryEntity> entities = industryDao.searchByKeyword(keyword);
        // 转换为响应对象
        return entities.stream().map(IndustryResponse::from).toList();
    }
    
    @Override
    public List<IndustryResponse> getChildrenByParentCode(String parentCode) {
        // 获取子节点
        List<IndustryEntity> entities = industryDao.listByParentCode(parentCode);
        // 转换为响应对象
        return entities.stream().map(IndustryResponse::from).toList();
    }

    // ===================================================== 私有方法 =====================================================

    /**
     * 递归收集所有实体（扁平化树形结构）
     */
    private void collectEntitiesRecursive(IndustryImportRequest request, String parentCode,
                                          int level, String parentPath, int sortOrder,
                                          List<IndustryEntity> allEntities) {
        // 构建完整路径
        String fullPath = StringUtils.hasText(parentPath)
                ? parentPath + "/" + request.getCode()
                : request.getCode();

        // 创建实体
        IndustryEntity entity = IndustryEntity.builder()
                .code(request.getCode())
                .name(request.getName())
                .parentCode(parentCode)
                .level(level)
                .fullPath(fullPath)
                .sortOrder(sortOrder)
                .build();

        allEntities.add(entity);

        // 递归处理子节点
        if (!CollectionUtils.isEmpty(request.getChildren())) {
            int childSortOrder = 0;
            for (IndustryImportRequest child : request.getChildren()) {
                collectEntitiesRecursive(child, request.getCode(),
                        level + 1, fullPath, childSortOrder++, allEntities);
            }
        }
    }

}

