package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.log.OperationLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper接口
 * 提供操作日志数据的数据库操作
 *
 * @author SmartAlumniRecord
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLogEntity> {

}

