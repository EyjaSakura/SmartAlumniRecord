package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.location.LocationEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户位置 Mapper
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface LocationMapper extends BaseMapper<LocationEntity> {
}

