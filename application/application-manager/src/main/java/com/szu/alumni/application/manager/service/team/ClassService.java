package com.szu.alumni.application.manager.service.team;

import com.szu.alumni.component.common.dto.clazz.request.ClassPagesRequest;
import com.szu.alumni.component.common.dto.clazz.request.ClassQueryRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.dto.page.PageResult;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 21:24
 */
public interface ClassService {
    /**
     * 删除班级
     * @param id id
     * @return 删除结果
     */
    Boolean deleteClass(Long id);

    /**
     * 更新班级信息
     * @param classEntity 班级信息
     * @return 更新结果
     */
    Boolean updateClass(ClassEntity classEntity);

    /**
     * 获取班级分页
     * @param request 请求
     * @return 分页结果
     */
    PageResult<ClassEntity> getClassPages(ClassPagesRequest request);

    /**
     * 添加班级
     * @param classEntity 班级信息
     * @return 添加结果
     */
    Boolean addClass(ClassEntity classEntity);

    List<ClassEntity> getClassList(ClassQueryRequest request);
}
