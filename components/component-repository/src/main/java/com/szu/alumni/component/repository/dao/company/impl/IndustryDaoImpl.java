package com.szu.alumni.component.repository.dao.company.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.company.IndustryEntity;
import com.szu.alumni.component.repository.dao.company.IndustryDao;
import com.szu.alumni.component.repository.mapper.IndustryMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 行业分类 DAO 实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class IndustryDaoImpl extends ServiceImpl<IndustryMapper, IndustryEntity> implements IndustryDao {
    
    @Override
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
    
    @Override
    public List<IndustryEntity> listByLevel(Integer level) {
        LambdaQueryWrapper<IndustryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IndustryEntity::getLevel, level)
               .orderByAsc(IndustryEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    @Override
    public IndustryEntity getByCode(String code) {
        LambdaQueryWrapper<IndustryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IndustryEntity::getCode, code)
               .last("LIMIT 1");
        
        return getOne(wrapper);
    }
    
    @Override
    public List<IndustryEntity> searchByKeyword(String keyword) {
        LambdaQueryWrapper<IndustryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(IndustryEntity::getName, keyword)
                          .or()
                          .like(IndustryEntity::getCode, keyword))
               .orderByAsc(IndustryEntity::getLevel, IndustryEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    @Override
    public boolean batchInsert(List<IndustryEntity> entities) {
        return saveBatch(entities, 500);
    }
    
    @Override
    public boolean truncate() {
        return remove(new LambdaQueryWrapper<>());
    }
}

