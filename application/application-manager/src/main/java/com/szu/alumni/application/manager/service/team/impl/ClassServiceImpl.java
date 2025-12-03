package com.szu.alumni.application.manager.service.team.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.team.ClassService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.clazz.request.ClassPagesRequest;
import com.szu.alumni.component.common.dto.clazz.request.ClassQueryRequest;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.repository.dao.clazz.ClassDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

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
    
    /**
     * 删除班级
     * 根据班级ID删除班级信息，需要验证数据权限
     *
     * @param id 班级ID
     * @return 是否成功
     */
    @Override
    @Log(module = "班级管理", action = "删除", description = "删除班级：ID=#{#id}")
    public Boolean deleteClass(Long id) {
        // 判断数据权限
        // 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
        Long collegeLeaderId = UserContextHolder.getCollegeLeaderId();
        ClassEntity classEntity = classDao.getById(id);
        AssertUtil.notNull(classEntity, "班级不存在");
        Long requestCollegeId = classEntity.getCollegeId();

        AssertUtil.isTrue(requestCollegeId.equals(collegeLeaderId) || collegeLeaderId == 0L, "无权限删除该学院的班级");
        return classDao.removeById(id);
    }

    @Override
    @Log(module = "班级管理", action = "修改", description = "修改班级：ID=#{#classEntity.id}")
    public Boolean updateClass(ClassEntity classEntity) {
        // 判断数据权限
        // 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
        Long collegeLeaderId = UserContextHolder.getCollegeLeaderId();
        Long requestCollegeId = classEntity.getCollegeId();

        AssertUtil.isTrue(requestCollegeId.equals(collegeLeaderId) || collegeLeaderId == 0L, "无权限修改该学院的班级信息");
        return classDao.updateById(classEntity);
    }

    @Override
    public PageResult<ClassEntity> getClassPages(ClassPagesRequest request) {
        // 判断数据权限
        // 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
        Long collegeLeaderId = UserContextHolder.getCollegeLeaderId();
        Long requestCollegeId = request.getCollegeId();

        AssertUtil.isTrue(requestCollegeId.equals(collegeLeaderId) || collegeLeaderId == 0L, "无权限访问此学院");

        Page<ClassEntity> page = classDao.pageByCollegeId(requestCollegeId,request);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    @Log(module = "班级管理", action = "添加", description = "添加班级：#{#classEntity.className}")
    public Boolean addClass(ClassEntity classEntity) {
        // 判断数据权限
        // 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
        Long collegeLeaderId = UserContextHolder.getCollegeLeaderId();
        Long requestCollegeId = classEntity.getCollegeId();

        AssertUtil.isTrue(requestCollegeId.equals(collegeLeaderId) || collegeLeaderId == 0L, "无权限向该学院添加班级");
        return classDao.save(classEntity);
    }

    @Override
    public List<ClassEntity> getClassList(ClassQueryRequest request) {
        return classDao.listByQueryRequest(request);
    }
}
