package com.szu.alumni.application.community.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.ClassService;
import com.szu.alumni.component.common.dto.community.request.ClassPagesRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.repository.dao.clazz.ClassDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.util.AssertUtil;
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
    public Boolean addClass(ClassEntity classEntity) {
        // 判断数据权限
        // 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
        Long collegeLeaderId = UserContextHolder.getCollegeLeaderId();
        Long requestCollegeId = classEntity.getCollegeId();

        AssertUtil.isTrue(requestCollegeId.equals(collegeLeaderId) || collegeLeaderId == 0L, "无权限向该学院添加班级");
        return classDao.save(classEntity);
    }
}
