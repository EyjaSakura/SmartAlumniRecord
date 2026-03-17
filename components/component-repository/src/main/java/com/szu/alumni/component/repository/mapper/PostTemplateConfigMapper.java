package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostTemplateConfigEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子模板配置Mapper
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostTemplateConfigMapper extends BaseMapper<PostTemplateConfigEntity> {
}
