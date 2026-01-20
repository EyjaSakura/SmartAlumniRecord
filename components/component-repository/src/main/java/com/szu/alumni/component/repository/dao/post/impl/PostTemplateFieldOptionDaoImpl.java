package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostTemplateFieldOptionEntity;
import com.szu.alumni.component.repository.dao.post.PostTemplateFieldOptionDao;
import com.szu.alumni.component.repository.mapper.PostTemplateFieldOptionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 帖子模板字段选项数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Repository
public class PostTemplateFieldOptionDaoImpl extends ServiceImpl<PostTemplateFieldOptionMapper, PostTemplateFieldOptionEntity> implements PostTemplateFieldOptionDao {

    @Override
    public List<PostTemplateFieldOptionEntity> listEnabledByOptionGroupOrderBySortOrder(String optionGroup) {
        return lambdaQuery()
                .eq(PostTemplateFieldOptionEntity::getOptionGroup, optionGroup)
                .eq(PostTemplateFieldOptionEntity::getIsEnabled, true)
                .orderByAsc(PostTemplateFieldOptionEntity::getSortOrder)
                .list();
    }

    @Override
    public List<PostTemplateFieldOptionEntity> listEnabledByOptionGroupsOrderBySortOrder(List<String> optionGroups) {
        return lambdaQuery()
                .in(PostTemplateFieldOptionEntity::getOptionGroup, optionGroups)
                .eq(PostTemplateFieldOptionEntity::getIsEnabled, true)
                .orderByAsc(PostTemplateFieldOptionEntity::getOptionGroup)
                .orderByAsc(PostTemplateFieldOptionEntity::getSortOrder)
                .list();
    }

    @Override
    public boolean existsByOptionGroupAndValue(String optionGroup, String optionValue) {
        return lambdaQuery()
                .eq(PostTemplateFieldOptionEntity::getOptionGroup, optionGroup)
                .eq(PostTemplateFieldOptionEntity::getOptionValue, optionValue)
                .count() > 0;
    }

    @Override
    public boolean existsByOptionGroupAndValueExcludeId(String optionGroup, String optionValue, Long excludeId) {
        return lambdaQuery()
                .eq(PostTemplateFieldOptionEntity::getOptionGroup, optionGroup)
                .eq(PostTemplateFieldOptionEntity::getOptionValue, optionValue)
                .ne(PostTemplateFieldOptionEntity::getId, excludeId)
                .count() > 0;
    }

    @Override
    public int deleteByOptionGroup(String optionGroup) {
        return lambdaUpdate()
                .eq(PostTemplateFieldOptionEntity::getOptionGroup, optionGroup)
                .remove() ? 1 : 0;
    }

    @Override
    public int deleteByOptionGroups(List<String> optionGroups) {
        if (optionGroups == null || optionGroups.isEmpty()) {
            return 0;
        }
        return lambdaUpdate()
                .in(PostTemplateFieldOptionEntity::getOptionGroup, optionGroups)
                .remove() ? 1 : 0;
    }
}
