package com.szu.alumni.component.excel.provider;

import com.szu.alumni.component.common.entity.dict.DictItemEntity;
import com.szu.alumni.component.feign.client.manager.DictClient;
import com.szu.alumni.framework.excel.handler.DictDataProvider;
import com.szu.alumni.framework.excel.vo.DictItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 11:05
 */

@Component
@Slf4j
@RequiredArgsConstructor
public class FeignDictDataProvider implements DictDataProvider {

    private final DictClient dictClient;

    /**
     * 根据字典类型获取所有字典项
     *
     * @param dictType 字典类型
     * @return 字典项数组（空则返回空数组）
     */
    @Override
    public DictItem[] getDict(String dictType) {
        List<DictItemEntity> dictItemEntities = dictClient.getDictByDictType(dictType).getData();
        if (dictItemEntities != null && !dictItemEntities.isEmpty()) {
            return dictItemEntities.stream().map(dictItemEntity -> DictItem.builder()
                    .label(dictItemEntity.getLabel())
                    .value(dictItemEntity.getItemValue())
                    .build()).toArray(DictItem[]::new);
        }
        return null;

    }
}
