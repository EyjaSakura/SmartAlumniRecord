package com.szu.alumni.application.community.service.industry.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.application.community.service.industry.IndustryService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.industry.request.IndustryImportRequest;
import com.szu.alumni.component.common.dto.industry.response.IndustryResponse;
import com.szu.alumni.component.common.dto.industry.response.IndustryTreeResponse;
import com.szu.alumni.component.common.entity.company.IndustryEntity;
import com.szu.alumni.component.repository.dao.company.IndustryDao;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;
    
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
        
        if (success) {
            log.info("成功导入 {} 条行业分类数据", allEntities.size());
            
            // 清空所有行业树缓存
            clearAllIndustryTreeCache();
            
            return allEntities.size();
        } else {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "行业数据导入失败");
        }
    }
    
    /**
     * 清空所有行业树缓存
     */
    private void clearAllIndustryTreeCache() {
        try {
            // 删除行业分类树缓存前缀的所有key
            Long deletedCount = redisClient.deleteByPrefix(CacheConstants.INDUSTRY_TREE_PREFIX);
            log.info("清空行业树缓存，删除了 {} 个缓存键", deletedCount);
        } catch (Exception e) {
            log.error("清空行业树缓存失败", e);
        }
    }
    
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
    
    @Override
    public List<IndustryTreeResponse> getIndustryTree() {
        // 查询所有第一层节点（大类：A-T）
        List<IndustryEntity> topLevelIndustries = industryDao.listByLevel(1);
        
        if (CollectionUtils.isEmpty(topLevelIndustries)) {
            return new ArrayList<>();
        }
        
        // 并行查询每个大类的树形结构（按第一层分片）
        List<IndustryTreeResponse> result = new ArrayList<>();
        
        for (IndustryEntity topEntity : topLevelIndustries) {
            // 尝试从缓存获取该大类的完整树
            IndustryTreeResponse cachedTree = getTreeFromCache(topEntity.getCode());
            
            if (cachedTree != null) {
                // 缓存命中
                result.add(cachedTree);
                log.debug("行业分类树缓存命中：code={}", topEntity.getCode());
            } else {
                // 缓存未命中，从数据库构建
                log.info("行业分类树缓存未命中，从数据库查询：code={}", topEntity.getCode());
                IndustryTreeResponse tree = buildTreeNode(topEntity);
                result.add(tree);
                
                // 异步重建缓存
                rebuildCacheAsync(topEntity.getCode(), tree);
            }
        }
        
        return result;
    }
    
    /**
     * 从缓存获取行业树（按大类）
     * 
     * @param topLevelCode 第一层大类代码（A-T）
     * @return 行业树节点，缓存不存在返回 null
     */
    private IndustryTreeResponse getTreeFromCache(String topLevelCode) {
        try {
            String cacheKey = CacheConstants.getIndustryTreeCacheKey(topLevelCode);
            return redisClient.get(cacheKey, new TypeReference<IndustryTreeResponse>() {});
        } catch (Exception e) {
            log.error("从缓存获取行业树失败：code={}", topLevelCode, e);
            return null;
        }
    }
    
    /**
     * 异步重建缓存（单个大类）
     * 使用 CacheAsyncHelper 异步写入缓存，避免阻塞主线程
     * 
     * @param topLevelCode 第一层大类代码
     * @param tree 行业树节点
     */
    private void rebuildCacheAsync(String topLevelCode, IndustryTreeResponse tree) {
        cacheAsyncHelper.execute(() -> {
            String cacheKey = CacheConstants.getIndustryTreeCacheKey(topLevelCode);
            boolean success = redisClient.set(cacheKey, tree, CacheConstants.ExpireTime.INDUSTRY_TREE_EXPIRE);
            
            if (success) {
                log.info("异步重建行业树缓存成功：code={}, cacheKey={}", topLevelCode, cacheKey);
            } else {
                log.warn("异步重建行业树缓存失败：code={}, cacheKey={}", topLevelCode, cacheKey);
            }
        });
    }
    
    /**
     * 构建树形节点（递归）
     */
    private IndustryTreeResponse buildTreeNode(IndustryEntity entity) {
        IndustryTreeResponse node = IndustryTreeResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .parentCode(entity.getParentCode())
                .level(entity.getLevel())
                .build();
        
        // 查询子节点
        List<IndustryEntity> children = industryDao.listByParentCode(entity.getCode());
        if (!CollectionUtils.isEmpty(children)) {
            List<IndustryTreeResponse> childNodes = children.stream()
                    .map(this::buildTreeNode)
                    .collect(Collectors.toList());
            node.setChildren(childNodes);
        }
        
        return node;
    }
    
    @Override
    public List<IndustryResponse> searchIndustries(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return new ArrayList<>();
        }
        
        List<IndustryEntity> entities = industryDao.searchByKeyword(keyword);
        
        return entities.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 实体转响应对象
     */
    private IndustryResponse convertToResponse(IndustryEntity entity) {
        return IndustryResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .parentCode(entity.getParentCode())
                .level(entity.getLevel())
                .fullPath(entity.getFullPath())
                .build();
    }
}

