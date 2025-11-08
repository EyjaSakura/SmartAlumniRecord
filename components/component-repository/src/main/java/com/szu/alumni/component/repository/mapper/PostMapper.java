package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子Mapper接口
 * 提供帖子数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostMapper extends BaseMapper<PostEntity> {

}

