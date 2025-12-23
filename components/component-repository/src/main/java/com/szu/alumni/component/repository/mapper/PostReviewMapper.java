package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostReviewEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子审核 Mapper 接口
 * 
 * @author SZU Alumni Team
 */
@Mapper
public interface PostReviewMapper extends BaseMapper<PostReviewEntity> {
}

