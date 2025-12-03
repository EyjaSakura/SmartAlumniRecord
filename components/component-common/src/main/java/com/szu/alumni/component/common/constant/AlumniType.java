package com.szu.alumni.component.common.constant;

import lombok.Getter;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 20:41
 */
@Getter
public enum AlumniType {
    //未知
    NONE(0),
    //本科
    UNDERGRADUATE(1),
    //硕士
    MASTER(2),
    //博士
    DOCTOR(3);

    private final Integer code;

    AlumniType(Integer code) {
        this.code = code;
    }

}
