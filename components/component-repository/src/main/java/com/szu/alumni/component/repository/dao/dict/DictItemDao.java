package com.szu.alumni.component.repository.dao.dict;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.dict.request.DictItemPagesRequest;
import com.szu.alumni.component.common.entity.dict.DictItemEntity;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:27
 */
public interface DictItemDao extends IService<DictItemEntity> {
    Page<DictItemEntity> getDictItemPage(DictItemPagesRequest request);

    List<DictItemEntity> getDictItemByDictType(String dictType);

    DictItemEntity checkDictItem(String dictType, String label);
}
