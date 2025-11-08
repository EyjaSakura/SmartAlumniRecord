package com.szu.alumni.component.repository.dao.company;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.company.CompanyEntity;

import java.util.List;

/**
 * 企业表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface CompanyDao extends IService<CompanyEntity> {
    
    /**
     * 根据企业名称查询企业
     * 
     * @param companyName 企业名称
     * @return 企业实体
     */
    CompanyEntity getOneByCompanyName(String companyName);
    
    /**
     * 根据创建人ID查询企业列表
     * 
     * @param creatorUserId 创建人ID
     * @return 企业列表
     */
    List<CompanyEntity> listByCreatorUserId(Long creatorUserId);
    
    /**
     * 根据行业查询企业列表
     * 
     * @param industry 行业
     * @return 企业列表
     */
    List<CompanyEntity> listByIndustry(String industry);
    
    /**
     * 企业浏览次数+1
     * 
     * @param companyId 企业ID
     * @return 是否成功
     */
    boolean increaseViewCount(Long companyId);
}

