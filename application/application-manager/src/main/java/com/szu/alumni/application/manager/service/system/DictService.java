package com.szu.alumni.application.manager.service.system;

import com.szu.alumni.component.common.dto.dict.request.*;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.dict.DictEntity;
import com.szu.alumni.component.common.entity.dict.DictItemEntity;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:25
 */
public interface DictService {
    DictEntity getDictById(Long id);

    PageResult<DictEntity> getDictPage(DictPagesRequest request);

    boolean saveDict(CreateDictRequest createDictRequest);

    boolean removeDictById(Long id);

    boolean updateDict(UpdateDictRequest dictEntity);

    PageResult<DictItemEntity> getDictItemPage(DictItemPagesRequest request);

    DictItemEntity getDictItemById(Long id);

    boolean saveDictItem(CreateDictItemRequest dictItemEntity);

    boolean updateDictItem(UpdateDictItemRequest dictItemEntity);

    boolean removeDictItemById(Long id);

    List<DictItemEntity> getDictItemByDictType(String dictType);

    Boolean checkDictByDictType(String dictType);

    Boolean checkDictItem(String dictType, String label);
}
