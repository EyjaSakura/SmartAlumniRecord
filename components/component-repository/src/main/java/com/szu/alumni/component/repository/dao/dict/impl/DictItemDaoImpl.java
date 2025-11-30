package com.szu.alumni.component.repository.dao.dict.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.dict.request.DictItemPagesRequest;
import com.szu.alumni.component.common.entity.dict.DictItemEntity;
import com.szu.alumni.component.repository.dao.dict.DictItemDao;
import com.szu.alumni.component.repository.mapper.DictItemMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:27
 */
@Service
public class DictItemDaoImpl extends ServiceImpl<DictItemMapper, DictItemEntity> implements DictItemDao {
    @Override
    public Page<DictItemEntity> getDictItemPage(DictItemPagesRequest request) {
        Page<DictItemEntity> page = new Page<>(request.getCurrent(), request.getSize());
        return lambdaQuery()
                .eq(DictItemEntity::getDictId, request.getDictId())
                .page(page);

    }

    @Override
    public List<DictItemEntity> getDictItemByDictType(String dictType) {
        return lambdaQuery()
                .eq(DictItemEntity::getDictType, dictType)
                .list();
    }

    @Override
    public DictItemEntity checkDictItem(String dictType, String label) {
        return lambdaQuery().select(DictItemEntity::getId)
                .eq(DictItemEntity::getDictType, dictType)
                .eq(DictItemEntity::getLabel, label)
                .one();
    }
}
