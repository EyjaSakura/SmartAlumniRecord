package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostTipEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子打赏 Mapper
 */
@Mapper
public interface PostTipMapper extends BaseMapper<PostTipEntity> {
}
