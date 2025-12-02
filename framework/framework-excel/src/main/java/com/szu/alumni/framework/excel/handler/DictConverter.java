package com.szu.alumni.framework.excel.handler;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 10:46
 */
import com.szu.alumni.framework.excel.annotation.DictTypeProperty;
import com.szu.alumni.framework.excel.exception.ExcelReadException;
import com.szu.alumni.framework.excel.utils.SpringBeanUtils;
import com.szu.alumni.framework.excel.vo.DictItem;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DictConverter {
    // 字典缓存：dictType -> label→value映射
    private static final Map<String, Map<String, String>> DICT_CACHE = new ConcurrentHashMap<>();

    /**
     * 处理对象的字典字段转换（核心方法）
     * @param data Excel解析后的VO对象
     */
    public void convertDictFields(Object data) {
        if (data == null) return;

        // 遍历所有字段，处理带DictTypeProperty注解的字段
        Field[] fields = data.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (!field.isAnnotationPresent(DictTypeProperty.class)) {
                continue;
            }
            processDictField(data, field);
        }
    }

    /**
     * 处理单个字典字段
     */
    private void processDictField(Object data, Field field) {
        try {
            DictTypeProperty annotation = field.getAnnotation(DictTypeProperty.class);
            String dictType = annotation.value();
            field.setAccessible(true);

            // 获取Excel原始值
            Object originalValueObj = field.get(data);
            if (originalValueObj == null || originalValueObj.toString().isEmpty()) {
                return;
            }
            String originalValue = originalValueObj.toString();

            // 获取字典映射关系（调用工具类获取Bean）
            Map<String, String> labelToValueMap = getDictMap(dictType);
            if (!labelToValueMap.containsKey(originalValue)) {
                throw new ExcelReadException(
                        String.format("字典类型[%s]未找到标签[%s]对应的值", dictType, originalValue)
                );
            }

            // 替换为字典值
            field.set(data, labelToValueMap.get(originalValue));
        } catch (IllegalAccessException e) {
            throw new ExcelReadException("字典字段赋值失败：" + field.getName(), e);
        }
    }

    /**
     * 获取字典映射（缓存+工具类获取Bean）
     */
    private Map<String, String> getDictMap(String dictType) {
        // 缓存命中直接返回
        if (DICT_CACHE.containsKey(dictType)) {
            return DICT_CACHE.get(dictType);
        }

        // 1. 调用工具类获取DictDataProvider（核心：无@Autowired，纯工具类调用）
        DictDataProvider dictDataProvider = SpringBeanUtils.getBean(DictDataProvider.class);
        if (dictDataProvider == null) {
            throw new ExcelReadException("未找到DictDataProvider实现类，无法解析字典");
        }

        // 2. 获取字典项
        DictItem[] dictItems = dictDataProvider.getDict(dictType);
        if (dictItems == null || dictItems.length == 0) {
            throw new ExcelReadException("字典类型[" + dictType + "]无可用字典项");
        }

        // 3. 转换为label→value映射并缓存
        Map<String, String> labelToValueMap = Arrays.stream(dictItems)
                .collect(Collectors.toMap(DictItem::getLabel, DictItem::getValue, (k1, k2) -> k1));
        DICT_CACHE.put(dictType, labelToValueMap);
        return labelToValueMap;
    }

    /**
     * 清空字典缓存（可选，字典更新时调用）
     */
    public void clearDictCache() {
        DICT_CACHE.clear();
    }
}
