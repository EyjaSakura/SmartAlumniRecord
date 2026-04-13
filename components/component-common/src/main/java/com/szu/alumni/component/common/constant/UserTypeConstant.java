package com.szu.alumni.component.common.constant;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/11/27 12:59
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 *  用户类型常量
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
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
    ADMIN(5),
    /**
     *  虚拟用户
     */
    VIRTUAL_USER(6),

    /**
     * 后台发帖用户
     */
    BACKGROUND_POST_USER(7);



    private Integer value;
}
