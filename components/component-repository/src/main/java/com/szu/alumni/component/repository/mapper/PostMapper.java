package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 帖子Mapper接口
 * 提供帖子数据的数据库操作
 * 
 * @author SmartAlumniRecord
 */
@Mapper
public interface PostMapper extends BaseMapper<PostEntity> {
    
    /**
     * 分页查询帖子列表（支持与用户表连表查询）
     * 
     * @param page               分页对象
     * @param request            查询条件对象
     * @param postStatusEnumList 帖子状态列表
     * @return 分页结果
     */
    Page<PostEntity> pagePostsWithUser(
            Page<PostEntity> page,
            @Param("request") PostQueryRequest request,
            @Param("statusList") List<PostStatusEnum> postStatusEnumList
    );
}

