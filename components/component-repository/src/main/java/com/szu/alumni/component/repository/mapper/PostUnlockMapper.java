package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.post.PostUnlockEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子解锁 Mapper
 */
@Mapper
public interface PostUnlockMapper extends BaseMapper<PostUnlockEntity> {
}
