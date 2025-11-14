package com.szu.alumni.application.community.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.ClassService;
import com.szu.alumni.component.common.dto.community.request.ClassPagesRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.vo.PageResult;
import com.szu.alumni.component.repository.dao.clazz.ClassDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 21:25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements ClassService {

    private final ClassDao classDao;
    @Override
    public Boolean deleteClass(Long id) {
        return classDao.deleteClassByLeader(UserContextHolder.getCollegeLeaderId(), id);
    }

    @Override
    public Boolean updateClass(ClassEntity classEntity) {
        return classDao.updateByIdByLeader(UserContextHolder.getCollegeLeaderId(), classEntity);
    }

    @Override
    public PageResult<ClassEntity> getClassPages(ClassPagesRequest request) {
        Long collegeLeaderId = UserContextHolder.getCollegeLeaderId();
        Page<ClassEntity> page = classDao.pageByCollegeLeaderId(collegeLeaderId,request);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Boolean addClass(ClassEntity classEntity) {
        // 设置对应学院id
        classEntity.setCollegeId(UserContextHolder.getCollegeLeaderId());
        return classDao.save(classEntity);
    }
}
