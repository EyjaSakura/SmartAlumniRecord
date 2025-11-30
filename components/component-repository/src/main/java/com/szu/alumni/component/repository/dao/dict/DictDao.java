package com.szu.alumni.component.repository.dao.dict;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.dict.request.DictPagesRequest;
import com.szu.alumni.component.common.entity.dict.DictEntity;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:26
 */
public interface DictDao extends IService<DictEntity> {
    Page<DictEntity> getDictPage(DictPagesRequest request);

    DictEntity checkDictByDictType(String dictType);
}
