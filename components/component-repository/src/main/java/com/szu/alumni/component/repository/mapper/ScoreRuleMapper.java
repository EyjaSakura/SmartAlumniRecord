package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 积分规则 Mapper 接口
 * 提供积分规则数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface ScoreRuleMapper extends BaseMapper<ScoreRuleEntity> {

}
