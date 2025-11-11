package com.szu.alumni.component.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色枚举
 * 定义系统中的所有角色类型
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum RoleEnum {

    /**
     * 超级管理员
     * 系统超级管理员，拥有所有权限
     */
    SUPER_ADMIN(1, "SUPER_ADMIN", "超级管理员", "系统超级管理员，拥有所有权限"),

    /**
     * 管理员
     * 普通管理员，可以管理用户和内容
     */
    ADMIN(2, "ADMIN", "管理员", "普通管理员，可以管理用户和内容"),

    /**
     * 学院管理员（档长）
     * 班级档长，可以管理班级信息和审核入班申请
     */
    COLLEGE_ADMIN(3, "COLLEGE_ADMIN", "学院管理员", "学院管理员，可以管理学院信息和审核入校申请"),

    /**
     * 教师
     * 教师角色
     */
    TEACHER(4, "TEACHER", "教师", "教师角色"),

    /**
     * 学生
     * 学生角色
     */
    STUDENT(5, "STUDENT", "学生", "学生角色"),

    /**
     * 校友
     * 校友角色
     */
    ALUMNI(6, "ALUMNI", "校友", "校友角色"),

    /**
     * 普通用户
     * 普通用户，基础权限
     */
    USER(7, "USER", "普通用户", "普通用户，基础权限");

    /**
     * 排序顺序
     */
    private final Integer sortOrder;

    /**
     * 角色编码（唯一标识）
     */
    private final String roleCode;

    /**
     * 角色名称
     */
    private final String roleName;

    /**
     * 角色描述
     */
    private final String description;

    /**
     * 根据角色编码获取角色枚举
     * 
     * @param roleCode 角色编码
     * @return 角色枚举，如果未找到返回null
     */
    public static RoleEnum getByRoleCode(String roleCode) {
        if (roleCode == null) {
            return null;
        }
        for (RoleEnum roleEnum : values()) {
            if (roleEnum.getRoleCode().equals(roleCode)) {
                return roleEnum;
            }
        }
        return null;
    }

    /**
     * 根据排序顺序获取角色枚举
     * 
     * @param sortOrder 排序顺序
     * @return 角色枚举，如果未找到返回null
     */
    public static RoleEnum getBySortOrder(Integer sortOrder) {
        if (sortOrder == null) {
            return null;
        }
        for (RoleEnum roleEnum : values()) {
            if (roleEnum.getSortOrder().equals(sortOrder)) {
                return roleEnum;
            }
        }
        return null;
    }

    /**
     * 判断角色编码是否有效
     * 
     * @param roleCode 角色编码
     * @return 是否有效
     */
    public static boolean isValid(String roleCode) {
        return getByRoleCode(roleCode) != null;
    }
}

