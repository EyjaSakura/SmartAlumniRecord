package com.szu.alumni.component.repository.dao.relation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.relation.UserCompanyEntity;
import com.szu.alumni.component.repository.dao.relation.UserCompanyDao;
import com.szu.alumni.component.repository.mapper.UserCompanyMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户企业关联表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserCompanyDaoImpl extends ServiceImpl<UserCompanyMapper, UserCompanyEntity> implements UserCompanyDao {
    
    @Override
    public List<Long> listCompanyIdsByUserId(Long userId) {
        // 根据用户ID查询企业ID列表
        return lambdaQuery()
                .eq(UserCompanyEntity::getUserId, userId)
                .list()
                .stream()
                .map(UserCompanyEntity::getCompanyId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Long> listUserIdsByCompanyId(Long companyId) {
        // 根据企业ID查询用户ID列表
        return lambdaQuery()
                .eq(UserCompanyEntity::getCompanyId, companyId)
                .list()
                .stream()
                .map(UserCompanyEntity::getUserId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<UserCompanyEntity> listCurrentByUserId(Long userId) {
        // 根据用户ID查询当前在职的企业关联列表
        return lambdaQuery()
                .eq(UserCompanyEntity::getUserId, userId)
                .eq(UserCompanyEntity::getIsCurrent, 1)
                .orderByDesc(UserCompanyEntity::getJoinDate)
                .list();
    }
    
    @Override
    public List<UserCompanyEntity> listByUserIdAndRelationshipType(Long userId, Integer relationshipType) {
        // 根据用户ID和关系类型查询企业关联列表
        return lambdaQuery()
                .eq(UserCompanyEntity::getUserId, userId)
                .eq(UserCompanyEntity::getRelationshipType, relationshipType)
                .orderByDesc(UserCompanyEntity::getJoinDate)
                .list();
    }
}

