package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作状态枚举
 * 定义操作的成功或失败状态
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum OperationStatusEnum implements IEnum<Integer> {

    /**
     * 成功
     */
    SUCCESS(1, "成功"),

    /**
     * 失败
     */
    FAILURE(0, "失败");

    /**
     * 状态值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final Integer value;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 根据值获取枚举
     * 
     * @param value 状态值
     * @return 对应的枚举，如果不存在则返回null
     */
    @JsonCreator
    public static OperationStatusEnum fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (OperationStatusEnum status : OperationStatusEnum.values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        return null;
    }
}

