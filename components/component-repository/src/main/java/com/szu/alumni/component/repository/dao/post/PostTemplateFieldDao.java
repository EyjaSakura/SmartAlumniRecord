package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldEntity;
import com.szu.alumni.component.repository.mapper.PostTemplateFieldMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * 帖子模板字段数据访问层
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class PostTemplateFieldDao extends ServiceImpl<PostTemplateFieldMapper, PostTemplateFieldEntity> implements IService<PostTemplateFieldEntity> {

    private final PostTemplateFieldMapper postTemplateFieldMapper;
}
