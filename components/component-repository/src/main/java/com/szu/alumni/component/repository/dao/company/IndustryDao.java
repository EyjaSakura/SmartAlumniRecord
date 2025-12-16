package com.szu.alumni.component.repository.dao.company;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.company.IndustryEntity;
import com.szu.alumni.component.repository.mapper.IndustryMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 行业分类 DAO
 * 
 * @author SmartAlumniRecord
 */
@Repository
public class IndustryDao extends ServiceImpl<IndustryMapper, IndustryEntity> {
    
    /**
     * 根据父级代码查询子行业
     * 
     * @param parentCode 父级代码
     * @return 子行业列表
     */
    public List<IndustryEntity> listByParentCode(String parentCode) {
        LambdaQueryWrapper<IndustryEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(parentCode)) {
            wrapper.eq(IndustryEntity::getParentCode, parentCode);
        } else {
            wrapper.isNull(IndustryEntity::getParentCode)
                   .or()
                   .eq(IndustryEntity::getParentCode, "");
        }
        
        wrapper.orderByAsc(IndustryEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    /**
     * 根据层级查询行业
     * 
     * @param level 层级
     * @return 行业列表
     */
    public List<IndustryEntity> listByLevel(Integer level) {
        LambdaQueryWrapper<IndustryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IndustryEntity::getLevel, level)
               .orderByAsc(IndustryEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    /**
     * 根据代码查询行业
     * 
     * @param code 行业代码
     * @return 行业实体
     */
    public IndustryEntity getByCode(String code) {
        LambdaQueryWrapper<IndustryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IndustryEntity::getCode, code)
               .last("LIMIT 1");
        
        return getOne(wrapper);
    }
    
    /**
     * 关键字搜索行业（模糊匹配名称或代码）
     * 
     * @param keyword 关键词
     * @return 行业列表
     */
    public List<IndustryEntity> searchByKeyword(String keyword) {
        LambdaQueryWrapper<IndustryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(IndustryEntity::getName, keyword)
                          .or()
                          .like(IndustryEntity::getCode, keyword))
               .orderByAsc(IndustryEntity::getLevel, IndustryEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    /**
     * 批量插入行业数据
     * 
     * @param entities 行业实体列表
     * @return 是否成功
     */
    public boolean batchInsert(List<IndustryEntity> entities) {
        return saveBatch(entities, 500);
    }
    
    /**
     * 清空所有数据
     * 
     * @return 是否成功
     */
    public boolean truncate() {
        return remove(new LambdaQueryWrapper<>());
    }
}

