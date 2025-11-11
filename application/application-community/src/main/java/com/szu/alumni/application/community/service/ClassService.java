package com.szu.alumni.application.community.service;

import com.szu.alumni.component.common.dto.community.request.ClassPagesRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.vo.PageResult;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 21:24
 */
public interface ClassService {
    Boolean deleteClass(Long id);

    Boolean updateClass(ClassEntity classEntity);

    PageResult<ClassEntity> getClassPages(ClassPagesRequest request);

    Boolean addClass(ClassEntity classEntity);
}
