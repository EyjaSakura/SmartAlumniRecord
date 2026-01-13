package com.szu.alumni.component.repository.dao.clazz.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.component.common.dto.clazz.request.ClassPagesRequest;
import com.szu.alumni.component.common.dto.clazz.request.ClassQueryRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.clazz.ClassDao;
import com.szu.alumni.component.repository.mapper.ClassMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 班级表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class ClassDaoImpl extends ServiceImpl<ClassMapper, ClassEntity> implements ClassDao {

    @Override
    public List<ClassEntity> listByCollegeId(Long collegeId) {
        // 根据学院ID查询班级列表
        return lambdaQuery()
                .eq(ClassEntity::getCollegeId, collegeId)
                .eq(ClassEntity::getStatus, 1)
                .orderByDesc(ClassEntity::getGrade)
                .list();
    }
    
    @Override
    public List<ClassEntity> listByGrade(Integer grade) {
        // 根据年级查询班级列表
        return lambdaQuery()
                .eq(ClassEntity::getGrade, grade)
                .eq(ClassEntity::getStatus, 1)
                .list();
    }

    @Override
    public Page<ClassEntity> pageByCollegeId(Long requestCollegeId, ClassPagesRequest request) {
        // 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
        return lambdaQuery()
                .eq(requestCollegeId != 0, ClassEntity::getCollegeId, requestCollegeId)
                .eq(request.getGrade() != null, ClassEntity::getGrade, request.getGrade())
                .like(StrUtil.isNotBlank(request.getClassName()), ClassEntity::getClassName, request.getClassName())
                .like(StrUtil.isNotBlank(request.getMajor()), ClassEntity::getMajor, request.getMajor())
                .eq(request.getClassType() != null, ClassEntity::getClassType, request.getClassType())
                .eq(request.getStatus() != null, ClassEntity::getStatus, request.getStatus())
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    /**
     * 获取所有启用的班级
     * 返回 id - 名称 - 年级 的班级列表
     *
     * @return 班级
     */
    @Override
    public List<ClassEntity> listEnabledClass() {
        return lambdaQuery()
                .select(ClassEntity::getId, ClassEntity::getClassName, ClassEntity::getGrade)
                .eq(ClassEntity::getStatus, StatusEnum.ENABLE.getCode())
                .list();
    }

    /**
     * 根据查询条件查询班级列表
     *
     * @param request 查询条件
     * @return 班级列表
     */
    @Override
    public List<ClassEntity> listByQueryRequest(ClassQueryRequest request) {
        // 创建查询条件
        return lambdaQuery()
                .eq(request.getCollegeId() != null, ClassEntity::getCollegeId, request.getCollegeId())
                .eq(request.getGrade() != null, ClassEntity::getGrade, request.getGrade())
                .eq(request.getClassType() != null, ClassEntity::getClassType, request.getClassType())
                .like(StrUtil.isNotBlank(request.getClassName()), ClassEntity::getClassName, request.getClassName())
                .like(StrUtil.isNotBlank(request.getMajor()), ClassEntity::getMajor, request.getMajor())
                .list();
    }

    /**
     * 根据班级ID列表查询班级列表
     *
     * @param classIds 班级ID列表
     * @return 班级列表
     */
    @Override
    public List<ClassEntity> getClassListByIds(List<Long> classIds) {
        return lambdaQuery()
                .in(ClassEntity::getId, classIds)
                .list();
    }
}

