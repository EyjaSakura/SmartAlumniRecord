package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldOptionEntity;
import com.szu.alumni.component.repository.mapper.PostTemplateFieldOptionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * 帖子模板字段选项数据访问层
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class PostTemplateFieldOptionDao extends ServiceImpl<PostTemplateFieldOptionMapper, PostTemplateFieldOptionEntity> implements IService<PostTemplateFieldOptionEntity> {

    private final PostTemplateFieldOptionMapper postTemplateFieldOptionMapper;
}
