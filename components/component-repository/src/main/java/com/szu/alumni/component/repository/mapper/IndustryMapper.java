package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.company.IndustryEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 行业分类 Mapper
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface IndustryMapper extends BaseMapper<IndustryEntity> {
    
}

