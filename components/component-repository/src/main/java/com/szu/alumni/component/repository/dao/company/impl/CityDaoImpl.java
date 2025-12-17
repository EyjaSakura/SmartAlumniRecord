package com.szu.alumni.component.repository.dao.company.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.company.CityEntity;
import com.szu.alumni.component.repository.dao.company.CityDao;
import com.szu.alumni.component.repository.mapper.CityMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 地区城市 DAO 实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class CityDaoImpl extends ServiceImpl<CityMapper, CityEntity> implements CityDao {
    
    @Override
    public List<CityEntity> listByParentCode(String parentCode) {
        LambdaQueryWrapper<CityEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(parentCode)) {
            wrapper.eq(CityEntity::getParentCode, parentCode);
        } else {
            wrapper.isNull(CityEntity::getParentCode)
                   .or()
                   .eq(CityEntity::getParentCode, "");
        }
        
        wrapper.orderByAsc(CityEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    @Override
    public List<CityEntity> listByLevel(Integer level) {
        LambdaQueryWrapper<CityEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CityEntity::getLevel, level)
               .orderByAsc(CityEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    @Override
    public CityEntity getByCode(String code) {
        LambdaQueryWrapper<CityEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CityEntity::getCode, code)
               .last("LIMIT 1");
        
        return getOne(wrapper);
    }
    
    @Override
    public List<CityEntity> searchByKeyword(String keyword) {
        LambdaQueryWrapper<CityEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.like(CityEntity::getName, keyword)
                          .or()
                          .like(CityEntity::getCode, keyword))
               .orderByAsc(CityEntity::getLevel, CityEntity::getSortOrder);
        
        return list(wrapper);
    }
    
    @Override
    public boolean batchInsert(List<CityEntity> entities) {
        return saveBatch(entities, 500);
    }
    
    @Override
    public boolean truncate() {
        return remove(new LambdaQueryWrapper<>());
    }
}

