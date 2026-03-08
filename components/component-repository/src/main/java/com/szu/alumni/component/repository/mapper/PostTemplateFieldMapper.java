package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子模板字段Mapper
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostTemplateFieldMapper extends BaseMapper<PostTemplateFieldEntity> {
}
