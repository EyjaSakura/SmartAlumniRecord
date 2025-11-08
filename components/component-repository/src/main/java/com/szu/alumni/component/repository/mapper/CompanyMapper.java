package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.company.CompanyEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 企业Mapper接口
 * 提供企业数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface CompanyMapper extends BaseMapper<CompanyEntity> {

}

