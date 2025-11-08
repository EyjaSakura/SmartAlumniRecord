package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.relation.UserCompanyEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户企业关联Mapper接口
 * 提供用户企业关联数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface UserCompanyMapper extends BaseMapper<UserCompanyEntity> {

}

