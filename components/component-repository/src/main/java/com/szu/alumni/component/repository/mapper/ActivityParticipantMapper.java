package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.activity.ActivityParticipantEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动参与Mapper接口
 * 提供活动参与数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface ActivityParticipantMapper extends BaseMapper<ActivityParticipantEntity> {

}

