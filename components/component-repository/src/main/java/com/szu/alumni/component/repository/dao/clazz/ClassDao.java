package com.szu.alumni.component.repository.dao.clazz;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.community.request.ClassPagesRequest;
import com.szu.alumni.component.common.entity.clazz.ClassEntity;

import java.util.List;

/**
 * 班级表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface ClassDao extends IService<ClassEntity> {
    
    /**
     * 根据班级编码查询班级
     * 
     * @param classCode 班级编码
     * @return 班级实体
     */
    ClassEntity getOneByClassCode(String classCode);
    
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
     * @param collegeLeaderId 档长id
     * @return 班级列表
     */
    Page<ClassEntity> pageByCollegeLeaderId(Long collegeLeaderId, ClassPagesRequest request);

    /**
     * 根据管理员的 管理学院id（是否有操作权限） 和班级id 删除班级
     */
    Boolean deleteClassByLeader(Long collegeLeaderId, Long classId);

    /**
     * 根据管理员的 管理学院id（是否有操作权限） 和班级id 修改班级信息
     */
    Boolean updateByIdByLeader(Long collegeLeaderId, ClassEntity classEntity);


}

