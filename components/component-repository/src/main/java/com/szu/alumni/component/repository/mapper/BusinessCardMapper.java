package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.card.BusinessCardEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 名片Mapper接口
 * 提供名片数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface BusinessCardMapper extends BaseMapper<BusinessCardEntity> {

}

