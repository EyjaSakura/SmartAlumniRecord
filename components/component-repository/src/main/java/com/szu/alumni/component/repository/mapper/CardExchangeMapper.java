package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.card.CardExchangeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 名片交换Mapper接口
 * 提供名片交换数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface CardExchangeMapper extends BaseMapper<CardExchangeEntity> {

}

