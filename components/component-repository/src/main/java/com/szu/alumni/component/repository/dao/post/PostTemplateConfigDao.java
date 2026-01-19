package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostTemplateConfigEntity;
import com.szu.alumni.component.repository.mapper.PostTemplateConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

/**
 * 帖子模板配置数据访问层
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class PostTemplateConfigDao extends ServiceImpl<PostTemplateConfigMapper, PostTemplateConfigEntity> implements IService<PostTemplateConfigEntity> {

    private final PostTemplateConfigMapper postTemplateConfigMapper;
}
