package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 模板字段类型枚举
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum FieldTypeEnum implements IEnum<String> {

    /**
     * 文本类型（包含单行文本、多行文本、数字、日期、日期时间）
     * 传入值为字符串，前端根据字段编码判断具体渲染形式
     */
    TEXT("TEXT", "文本"),

    /**
     * 选择类型（包含下拉选择、单选框、多选框）
     * 需要配置选项列表，前端根据需要渲染为下拉框或单选/多选框
     */
    SELECT("SELECT", "选择");

    /**
     * 类型值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final String value;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 根据值获取枚举
     * 
     * @param value 类型值
     * @return 对应的枚举，如果不存在则返回null
     */
    @JsonCreator
    public static FieldTypeEnum fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (FieldTypeEnum type : FieldTypeEnum.values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断字段类型是否需要选项列表
     * 
     * @return 是否需要选项
     */
    public boolean needOptions() {
        return this == SELECT;
    }
}
