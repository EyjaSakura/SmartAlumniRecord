package com.szu.alumni.application.community.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.ClassService;
import com.szu.alumni.component.common.dto.community.request.ClassPagesRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.vo.PageResult;
import com.szu.alumni.component.repository.dao.clazz.ClassDao;
import com.szu.alumni.framework.auth.context.UserContext;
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
        // 判断是否是该班级的档长
        ClassEntity byId = classDao.getById(id);
        if (byId != null && !byId.getLeaderUserId().equals(UserContextHolder.getUserId())) {
            return false;
        }
        return classDao.removeById(id);
    }

    @Override
    public Boolean updateClass(ClassEntity classEntity) {
        // 判断是否是该班级的档长
        if (classEntity != null && !classEntity.getLeaderUserId().equals(UserContextHolder.getUserId())) {
            return false;
        }
        return classDao.updateById(classEntity);
    }

    @Override
    public PageResult<ClassEntity> getClassPages(ClassPagesRequest request) {
        Long leaderUserId = UserContextHolder.getUserId();
        Page<ClassEntity> page = classDao.pageByLeaderUserId(leaderUserId,new Page<>(request.getCurrent(), request.getSize()));
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Boolean addClass(ClassEntity classEntity) {
        // 设置档长ID
        classEntity.setLeaderUserId(UserContextHolder.getUserId());
        return classDao.save(classEntity);
    }
}
