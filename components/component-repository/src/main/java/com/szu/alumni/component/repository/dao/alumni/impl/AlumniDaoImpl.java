package com.szu.alumni.component.repository.dao.alumni.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.alumni.request.AlumniPageRequest;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
import com.szu.alumni.component.repository.dao.alumni.AlumniDao;
import com.szu.alumni.component.repository.mapper.AlumniMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 19:29
 */
@Service
public class AlumniDaoImpl extends ServiceImpl<AlumniMapper, AlumniEntity> implements AlumniDao {
    @Override
    public AlumniEntity selectOneByNumber(String number) {
        return lambdaQuery()
                .select(AlumniEntity::getId)
                .eq(AlumniEntity::getNumber, number)
                .one();
    }

    @Override
    public Page<AlumniEntity> getAlumniPage(AlumniPageRequest request) {
        Page<AlumniEntity> page = new Page<>(request.getCurrent(), request.getSize());
        return lambdaQuery()
                .eq(request.getCollegeId() != null, AlumniEntity::getCollegeId, request.getCollegeId())
                .eq(request.getClassId() != null, AlumniEntity::getClassId, request.getClassId())
                .eq(request.getIdentity() != null, AlumniEntity::getIdentity, request.getIdentity())
                .eq(request.getGrade() != null, AlumniEntity::getGrade, request.getGrade())
                .eq(request.getStatus() != null, AlumniEntity::getStatus, request.getStatus())
                .like(StrUtil.isNotBlank(request.getName()), AlumniEntity::getName, request.getName())
                .likeRight(StrUtil.isNotBlank(request.getNumber()), AlumniEntity::getNumber, request.getNumber())
                .like(StrUtil.isNotBlank(request.getMajor()), AlumniEntity::getMajor, request.getMajor())
                .page(page);
    }

    @Override
    public List<AlumniEntity> getAlumniByName(String name) {
        return lambdaQuery()
                .eq(AlumniEntity::getName, name).list();
    }

    @Override
    public List<AlumniEntity> getAlumniListByIds(List<Long> ids) {
        return lambdaQuery()
                .in(AlumniEntity::getId, ids)
                .list();
    }
}
