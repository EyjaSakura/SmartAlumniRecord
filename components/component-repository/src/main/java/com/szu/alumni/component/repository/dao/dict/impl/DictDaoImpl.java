package com.szu.alumni.component.repository.dao.dict.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.dict.request.DictPagesRequest;
import com.szu.alumni.component.common.entity.dict.DictEntity;
import com.szu.alumni.component.repository.dao.dict.DictDao;
import com.szu.alumni.component.repository.mapper.DictMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:28
 */
@Service
public class DictDaoImpl extends ServiceImpl<DictMapper, DictEntity> implements DictDao {
    @Override
    public Page<DictEntity> getDictPage(DictPagesRequest request) {
        Page<DictEntity> page = new Page<>(request.getCurrent(), request.getSize());
        return lambdaQuery()
                .like(StrUtil.isNotBlank(request.getQuery()),DictEntity::getDescription, request.getQuery())
                .or(StrUtil.isNotBlank(request.getQuery()))
                .like(StrUtil.isNotBlank(request.getQuery()),DictEntity::getDictType, request.getQuery())
                .page(page);
    }

    @Override
    public DictEntity checkDictByDictType(String dictType) {
        return lambdaQuery()
                .select(DictEntity::getId, DictEntity::getDictType)
                .eq(DictEntity::getDictType, dictType)
                .one();
    }
}
