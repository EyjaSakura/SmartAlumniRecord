package com.szu.alumni.framework.excel.handler;

import com.szu.alumni.framework.excel.vo.DictItem;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 9:57
 */
/**
 * 字典数据提供器
 */
public interface DictDataProvider {
    /**
     * 根据字典类型获取所有字典项
     * @param dictType 字典类型
     * @return 字典项数组（空则返回空数组）
     */
    DictItem[] getDict(String dictType);
}