package com.szu.alumni.component.repository.dao.clazz.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.community.request.ClassPagesRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;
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
    public ClassEntity getOneByClassCode(String classCode) {
        // 根据班级编码查询班级
        return lambdaQuery()
                .eq(ClassEntity::getClassCode, classCode)
                .one();
    }
    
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
    public Page<ClassEntity> pageByCollegeLeaderId(Long collegeLeaderId, ClassPagesRequest request) {
        // 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
        return lambdaQuery()
                .eq(collegeLeaderId != 0, ClassEntity::getCollegeId, collegeLeaderId)
                .eq(request.getGrade() != null, ClassEntity::getGrade, request.getGrade())
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    @Override
    public Boolean deleteClassByLeader(Long collegeLeaderId, Long classId) {
        return lambdaUpdate()
                .eq(collegeLeaderId != 0,ClassEntity::getCollegeId, collegeLeaderId)
                .eq(ClassEntity::getId, classId)
                .remove();
    }

    @Override
    public Boolean updateByIdByLeader(Long collegeLeaderId, ClassEntity classEntity) {
        return lambdaUpdate()
                .eq(collegeLeaderId != 0,ClassEntity::getCollegeId, collegeLeaderId)
                .eq(ClassEntity::getId, classEntity.getId())
                .update(classEntity);
    }
}

