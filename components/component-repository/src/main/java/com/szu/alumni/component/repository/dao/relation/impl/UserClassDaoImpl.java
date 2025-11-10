package com.szu.alumni.component.repository.dao.relation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.relation.UserClassEntity;
import com.szu.alumni.component.repository.dao.relation.UserClassDao;
import com.szu.alumni.component.repository.mapper.UserClassMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户班级关联表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserClassDaoImpl extends ServiceImpl<UserClassMapper, UserClassEntity> implements UserClassDao {
    
    @Override
    public List<Long> listClassIdsByUserId(Long userId) {
        // 根据用户ID查询已通过审核的班级ID列表
        return lambdaQuery()
                .eq(UserClassEntity::getUserId, userId)
                .eq(UserClassEntity::getVerifyStatus, 2)
                .list()
                .stream()
                .map(UserClassEntity::getClassId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Long> listUserIdsByClassId(Long classId) {
        // 根据班级ID查询已通过审核的用户ID列表
        return lambdaQuery()
                .eq(UserClassEntity::getClassId, classId)
                .eq(UserClassEntity::getVerifyStatus, 2)
                .list()
                .stream()
                .map(UserClassEntity::getUserId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<UserClassEntity> listByClassIdAndVerifyStatus(Long classId, Integer verifyStatus) {
        // 根据班级ID和审核状态查询用户班级关联列表
        return lambdaQuery()
                .eq(UserClassEntity::getClassId, classId)
                .eq(UserClassEntity::getVerifyStatus, verifyStatus)
                .orderByDesc(UserClassEntity::getCreateTime)
                .list();
    }
}

