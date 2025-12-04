package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 位置可见级别枚举
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum VisibilityLevelEnum implements IEnum<Integer> {

    /**
     * 精确定位（约10米偏移）
     */
    PRECISE(1, "精确定位", 0.0001),

    /**
     * 模糊到区（约1公里偏移）
     */
    DISTRICT(2, "模糊到区", 0.01),

    /**
     * 模糊到市（约5公里偏移）
     */
    CITY(3, "模糊到市", 0.05);

    /**
     * 级别值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final Integer value;

    /**
     * 级别描述
     */
    private final String description;

    /**
     * 模糊偏移量（经纬度）
     */
    private final Double fuzzyOffset;

    /**
     * 根据值获取枚举
     * 
     * @param value 级别值
     * @return 对应的枚举，如果不存在则返回null
     */
    @JsonCreator
    public static VisibilityLevelEnum fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (VisibilityLevelEnum level : VisibilityLevelEnum.values()) {
            if (level.getValue().equals(value)) {
                return level;
            }
        }
        return null;
    }

    /**
     * 判断是否为有效的级别值
     * 
     * @param value 级别值
     * @return 是否有效
     */
    public static boolean isValid(Integer value) {
        return fromValue(value) != null;
    }

    /**
     * 获取模糊半径（米）
     * 
     * @return 模糊半径
     */
    public int getFuzzyRadiusMeters() {
        return switch (this) {
            case PRECISE -> 10;      // 10米
            case DISTRICT -> 1000;   // 1公里
            case CITY -> 5000;       // 5公里
        };
    }
}

