package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldEntity;
import com.szu.alumni.component.repository.dao.post.PostTemplateFieldDao;
import com.szu.alumni.component.repository.mapper.PostTemplateFieldMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 帖子模板字段数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Repository
public class PostTemplateFieldDaoImpl extends ServiceImpl<PostTemplateFieldMapper, PostTemplateFieldEntity> implements PostTemplateFieldDao {

    @Override
    public List<PostTemplateFieldEntity> listByTemplateCodeOrderBySortOrder(String templateCode) {
        return lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, templateCode)
                .orderByAsc(PostTemplateFieldEntity::getSortOrder)
                .list();
    }

    @Override
    public long countByTemplateCode(String templateCode) {
        return lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, templateCode)
                .count();
    }

    @Override
    public boolean existsByTemplateCodeAndFieldCode(String templateCode, String fieldCode) {
        return lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, templateCode)
                .eq(PostTemplateFieldEntity::getFieldCode, fieldCode)
                .count() > 0;
    }

    @Override
    public boolean existsByTemplateCodeAndFieldCodeExcludeId(String templateCode, String fieldCode, Long excludeId) {
        return lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, templateCode)
                .eq(PostTemplateFieldEntity::getFieldCode, fieldCode)
                .ne(PostTemplateFieldEntity::getId, excludeId)
                .count() > 0;
    }

    @Override
    public int deleteByTemplateCode(String templateCode) {
        return lambdaUpdate()
                .eq(PostTemplateFieldEntity::getTemplateCode, templateCode)
                .remove() ? 1 : 0;
    }

    @Override
    public List<String> listFieldCodesByTemplateCode(String templateCode) {
        return lambdaQuery()
                .eq(PostTemplateFieldEntity::getTemplateCode, templateCode)
                .list()
                .stream()
                .map(PostTemplateFieldEntity::getFieldCode)
                .toList();
    }

    @Override
    public PostTemplateFieldEntity getOneByFieldCode(String fieldCode) {
        return lambdaQuery()
                .eq(PostTemplateFieldEntity::getFieldCode, fieldCode)
                .eq(PostTemplateFieldEntity::getDeleted, 0)
                .one();
    }
}
