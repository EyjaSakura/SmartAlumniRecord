package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 定位类型枚举
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum LocationTypeEnum implements IEnum<Integer> {

    /**
     * GPS定位
     */
    GPS(1, "GPS定位"),

    /**
     * 基站定位
     */
    BASE_STATION(2, "基站定位"),

    /**
     * WiFi定位
     */
    WIFI(3, "WiFi定位"),

    /**
     * 手动输入
     */
    MANUAL(4, "手动输入");

    /**
     * 类型值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final Integer value;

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
    public static LocationTypeEnum fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (LocationTypeEnum type : LocationTypeEnum.values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为有效的类型值
     * 
     * @param value 类型值
     * @return 是否有效
     */
    public static boolean isValid(Integer value) {
        return fromValue(value) != null;
    }
}

