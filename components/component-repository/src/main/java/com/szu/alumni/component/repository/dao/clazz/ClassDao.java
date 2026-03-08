package com.szu.alumni.component.repository.dao.clazz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.clazz.request.ClassPagesRequest;
import com.szu.alumni.component.common.dto.clazz.request.ClassQueryRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;

import java.util.List;

/**
 * 班级表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface ClassDao extends IService<ClassEntity> {

    /**
     * 根据学院ID查询班级列表
     * 
     * @param collegeId 学院ID
     * @return 班级列表
     */
    List<ClassEntity> listByCollegeId(Long collegeId);
    
    /**
     * 根据年级查询班级列表
     * 
     * @param grade 年级
     * @return 班级列表
     */
    List<ClassEntity> listByGrade(Integer grade);

    /**
     * 根据学院管理员的 管理学院id 查询班级分页
     *
     * @param requestCollegeId 档长id
     * @return 班级列表
     */
    Page<ClassEntity> pageByCollegeId(Long requestCollegeId, ClassPagesRequest request);

    /**
     * 获取所有启用的班级
     * 返回 id - 名称 - 年级 的班级列表
     * @return 班级
     */
    List<ClassEntity> listEnabledClass();

    /**
     * 根据查询条件查询班级列表
     *
     * @param request 查询条件
     * @return 班级列表
     */
    List<ClassEntity> listByQueryRequest(ClassQueryRequest request);

    /**
     * 根据班级ID列表查询班级列表
     * @param classIds 班级ID列表
     * @return 班级列表
     */
    List<ClassEntity> getClassListByIds(List<Long> classIds);
}

