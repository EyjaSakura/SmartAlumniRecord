package com.szu.alumni.component.common.constant;

import lombok.Getter;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 13:01
 */

/**
 *  校友身份
 */
@Getter
public enum AlumniIdentity {
    /**
     *  学生
     */
    STUDENT(1),
    /**
     *  老师
     */
    TEACHER(2),
    /**
     *  校友
     */
    ALUMNI(3);

    private final Integer value;

    AlumniIdentity(Integer value) {
        this.value = value;
    }
}
