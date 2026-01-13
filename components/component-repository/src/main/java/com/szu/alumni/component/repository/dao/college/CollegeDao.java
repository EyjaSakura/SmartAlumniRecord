package com.szu.alumni.component.repository.dao.college;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.college.request.CollegePagesRequest;
import com.szu.alumni.component.common.entity.college.CollegeEntity;

import java.util.List;

/**
 * 学院表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface CollegeDao extends IService<CollegeEntity> {

    /**
     * 查询启用状态的学院列表
     * 返回 id - 名称 的学院列表
     * @return 学院列表
     */
    List<CollegeEntity> listEnabledColleges();

    /**
     * 分页查询学院列表
     *
     * @param request 分页查询请求
     * @return 分页结果
     */
    Page<CollegeEntity> PageColleges(CollegePagesRequest request);

    /**
     * 查询启用状态的学院字典列表 (id - 名称)
     *
     * @return 学院列表
     */
    List<CollegeEntity> dictListEnabledColleges();

    /**
     * 根据学院名称查询学院
     * @param collegeName 学院名称
     * @return 学院
     */
    CollegeEntity getOneByCollegeName(String collegeName);

    /**
     * 根据学院id列表查询学院列表
     * @param collegeIds 学院id列表
     * @return 学院列表
     */
    List<CollegeEntity> getCollegeListByIds(List<Long> collegeIds);
}

