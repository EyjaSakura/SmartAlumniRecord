package com.szu.alumni.component.repository.dao.college.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.community.request.CollegePagesRequest;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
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
    public CollegeEntity getOneByCollegeCode(String collegeCode) {
        // 根据学院编码查询学院
        return lambdaQuery()
                .eq(CollegeEntity::getCollegeCode, collegeCode)
                .one();
    }
    
    @Override
    public List<CollegeEntity> listEnabledColleges() {
        // 查询启用状态的学院列表，按排序顺序排列
        return lambdaQuery()
                .eq(CollegeEntity::getStatus, 1)
                .orderByAsc(CollegeEntity::getSortOrder)
                .list();
    }

    @Override
    public Page<CollegeEntity> PageColleges(CollegePagesRequest request) {
        // 分页查询学院列表
        return lambdaQuery()
                .like(StrUtil.isNotBlank(request.getCollegeCode()), CollegeEntity::getCollegeCode, request.getCollegeCode())
                .like(StrUtil.isNotBlank(request.getCollegeName()), CollegeEntity::getCollegeName, request.getCollegeName())
                .like(StrUtil.isNotBlank(request.getDean()), CollegeEntity::getDean, request.getDean())
                .eq(request.getStatus() != null, CollegeEntity::getStatus, request.getStatus())
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    @Override
    public List<CollegeEntity> dictListEnabledColleges() {
        return lambdaQuery()
                .select(CollegeEntity::getId, CollegeEntity::getCollegeName)
                .list();

    }
}

