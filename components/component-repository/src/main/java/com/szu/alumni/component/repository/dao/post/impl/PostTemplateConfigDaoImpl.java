package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostTemplateConfigEntity;
import com.szu.alumni.component.repository.dao.post.PostTemplateConfigDao;
import com.szu.alumni.component.repository.mapper.PostTemplateConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 帖子模板配置数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Repository
public class PostTemplateConfigDaoImpl extends ServiceImpl<PostTemplateConfigMapper, PostTemplateConfigEntity> implements PostTemplateConfigDao {

    @Override
    public List<PostTemplateConfigEntity> listAllOrderBySortOrder() {
        return lambdaQuery()
                .orderByAsc(PostTemplateConfigEntity::getSortOrder)
                .list();
    }

    @Override
    public List<PostTemplateConfigEntity> listEnabledOrderBySortOrder() {
        return lambdaQuery()
                .eq(PostTemplateConfigEntity::getIsEnabled, true)
                .orderByAsc(PostTemplateConfigEntity::getSortOrder)
                .orderByAsc(PostTemplateConfigEntity::getCreateTime)
                .list();
    }

    @Override
    public PostTemplateConfigEntity getByTemplateCode(String templateCode) {
        return lambdaQuery()
                .eq(PostTemplateConfigEntity::getTemplateCode, templateCode)
                .one();
    }

    @Override
    public boolean existsByTemplateCode(String templateCode) {
        return lambdaQuery()
                .eq(PostTemplateConfigEntity::getTemplateCode, templateCode)
                .count() > 0;
    }

    @Override
    public boolean existsByTemplateCodeExcludeId(String templateCode, Long excludeId) {
        return lambdaQuery()
                .eq(PostTemplateConfigEntity::getTemplateCode, templateCode)
                .ne(PostTemplateConfigEntity::getId, excludeId)
                .count() > 0;
    }
}
