package com.szu.alumni.component.repository.dao.company.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.company.CompanyEntity;
import com.szu.alumni.component.repository.dao.company.CompanyDao;
import com.szu.alumni.component.repository.mapper.CompanyMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 企业表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class CompanyDaoImpl extends ServiceImpl<CompanyMapper, CompanyEntity> implements CompanyDao {
    
    @Override
    public CompanyEntity getOneByCompanyName(String companyName) {
        // 根据企业名称查询企业
        return lambdaQuery()
                .eq(CompanyEntity::getCompanyName, companyName)
                .one();
    }
    
    @Override
    public List<CompanyEntity> listByCreatorUserId(Long creatorUserId) {
        // 根据创建人ID查询企业列表，按创建时间倒序
        return lambdaQuery()
                .eq(CompanyEntity::getCreatorUserId, creatorUserId)
                .eq(CompanyEntity::getStatus, 1)
                .orderByDesc(CompanyEntity::getCreateTime)
                .list();
    }
    
    @Override
    public List<CompanyEntity> listByIndustry(String industry) {
        // 根据行业查询企业列表
        return lambdaQuery()
                .eq(CompanyEntity::getIndustry, industry)
                .eq(CompanyEntity::getStatus, 1)
                .orderByDesc(CompanyEntity::getCreateTime)
                .list();
    }
    
    @Override
    public boolean increaseViewCount(Long companyId) {
        // 企业浏览次数+1
        return lambdaUpdate()
                .eq(CompanyEntity::getId, companyId)
                .setSql("view_count = view_count + 1")
                .update();
    }
}

