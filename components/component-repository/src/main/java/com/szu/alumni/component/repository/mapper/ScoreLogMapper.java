package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 积分流水 Mapper 接口
 * 提供积分流水数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface ScoreLogMapper extends BaseMapper<ScoreLogEntity> {

}
