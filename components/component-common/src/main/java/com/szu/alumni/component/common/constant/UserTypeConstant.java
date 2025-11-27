package com.szu.alumni.component.common.constant;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/11/27 12:59
 */

/**
 *  用户类型常量
 */
public enum UserTypeConstant {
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
    ALUMNI(3),
    /**
     *  游客
     */
    TOURIST(4),
    /**
     *  管理员
     */
    ADMIN(5);
    private final Integer value;

    UserTypeConstant(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }

}
