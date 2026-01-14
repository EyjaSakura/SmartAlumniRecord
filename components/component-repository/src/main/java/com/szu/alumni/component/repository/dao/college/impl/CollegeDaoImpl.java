package com.szu.alumni.component.repository.dao.college.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.college.request.CollegePagesRequest;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.college.CollegeDao;
import com.szu.alumni.component.repository.mapper.CollegeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学院表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class CollegeDaoImpl extends ServiceImpl<CollegeMapper, CollegeEntity> implements CollegeDao {

    @Override
    public List<CollegeEntity> listEnabledColleges() {
        // 查询启用状态的学院列表，按排序顺序排列
        return lambdaQuery()
                .select(CollegeEntity::getId, CollegeEntity::getCollegeName)
                .eq(CollegeEntity::getStatus, StatusEnum.ENABLE.getCode())
                .list();
    }

    @Override
    public Page<CollegeEntity> PageColleges(CollegePagesRequest request) {
        // 分页查询学院列表
        return lambdaQuery()
                .like(StrUtil.isNotBlank(request.getCollegeName()), CollegeEntity::getCollegeName, request.getCollegeName())
                .eq(request.getStatus() != null, CollegeEntity::getStatus, request.getStatus())
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    @Override
    public List<CollegeEntity> dictListEnabledColleges() {
        return lambdaQuery()
                .select(CollegeEntity::getId, CollegeEntity::getCollegeName)
                .list();

    }

    /**
     * 根据学院名称查询学院
     *
     * @param collegeName 学院名称
     * @return 学院
     */
    @Override
    public CollegeEntity getOneByCollegeName(String collegeName) {
        return lambdaQuery()
                .select(CollegeEntity::getId, CollegeEntity::getCollegeName)
                .eq(CollegeEntity::getCollegeName, collegeName)
                .one();
    }

    /**
     * 根据学院id列表查询学院列表
     *
     * @param collegeIds 学院id列表
     * @return 学院列表
     */
    @Override
    public List<CollegeEntity> getCollegeListByIds(List<Long> collegeIds) {
        if (collegeIds == null || collegeIds.isEmpty()) {
            return List.of(); // 返回空列表
        }

        return lambdaQuery()
                .in(CollegeEntity::getId, collegeIds)
                .list();
    }
}

