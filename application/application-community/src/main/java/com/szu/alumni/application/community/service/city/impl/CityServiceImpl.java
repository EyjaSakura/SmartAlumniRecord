package com.szu.alumni.application.community.service.city.impl;

import com.szu.alumni.application.community.service.city.CityService;
import com.szu.alumni.component.common.dto.city.request.CityImportRequest;
import com.szu.alumni.component.common.dto.city.response.CityResponse;
import com.szu.alumni.component.common.entity.company.CityEntity;
import com.szu.alumni.component.repository.dao.company.CityDao;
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
 * 地区城市服务实现
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {
    
    private final CityDao cityDao;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer importCities(List<CityImportRequest> cities) {
        if (CollectionUtils.isEmpty(cities)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "导入数据不能为空");
        }
        
        // 清空现有数据
        cityDao.truncate();
        log.info("已清空现有地区数据");
        
        // 收集所有要插入的实体
        List<CityEntity> allEntities = new ArrayList<>();
        int sortOrder = 0;
        
        for (CityImportRequest city : cities) {
            collectEntitiesRecursive(city, null, 1, "", sortOrder++, allEntities);
        }
        
        // 批量插入
        boolean success = cityDao.batchInsert(allEntities);
        AssertUtil.isTrue(success, "地区数据批量插入失败");

        log.info("成功导入 {} 条地区城市数据", allEntities.size());
        return allEntities.size();
    }
    
    @Override
    public List<CityResponse> searchCities(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return new ArrayList<>();
        }
        // 搜索
        List<CityEntity> entities = cityDao.searchByKeyword(keyword);
        // 转换为响应对象
        return entities.stream().map(CityResponse::from).toList();
    }
    
    @Override
    public List<CityResponse> getChildrenByParentCode(String parentCode) {
        // 获取子节点
        List<CityEntity> entities = cityDao.listByParentCode(parentCode);
        // 转换为响应对象
        return entities.stream().map(CityResponse::from).toList();
    }

    // ===================================================== 私有方法 =====================================================

    /**
     * 递归收集所有实体（扁平化树形结构）
     * 处理四级结构：省 → 市(citys) → 区县(areas) → 街道(towns)
     */
    private void collectEntitiesRecursive(CityImportRequest request, String parentCode,
                                          int level, String parentPath, int sortOrder,
                                          List<CityEntity> allEntities) {
        // 构建完整路径
        String fullPath = StringUtils.hasText(parentPath)
                ? parentPath + "/" + request.getCode()
                : request.getCode();

        // 创建实体
        CityEntity entity = CityEntity.builder()
                .code(request.getCode())
                .name(request.getName())
                .postCode(request.getPost_code())
                .parentCode(parentCode)
                .level(level)
                .fullPath(fullPath)
                .sortOrder(sortOrder)
                .build();

        allEntities.add(entity);

        // 递归处理子节点 - 根据不同层级使用不同的子节点字段
        List<CityImportRequest> children = getChildren(request, level);
        
        if (!CollectionUtils.isEmpty(children)) {
            int childSortOrder = 0;
            for (CityImportRequest child : children) {
                collectEntitiesRecursive(child, request.getCode(),
                        level + 1, fullPath, childSortOrder++, allEntities);
            }
        }
    }
    
    /**
     * 根据层级获取对应的子节点列表
     */
    private List<CityImportRequest> getChildren(CityImportRequest request, int level) {
        return switch (level) {
            case 1 -> request.getCitys();      // 省级 → 市级
            case 2 -> request.getAreas();      // 市级 → 区县级
            case 3 -> request.getTowns();      // 区县级 → 街道级
            default -> null;
        };
    }

}

