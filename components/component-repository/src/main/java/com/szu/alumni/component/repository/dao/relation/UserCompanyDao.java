package com.szu.alumni.component.repository.dao.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.relation.UserCompanyEntity;

import java.util.List;

/**
 * 用户企业关联表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserCompanyDao extends IService<UserCompanyEntity> {
    
    /**
     * 根据用户ID查询企业ID列表
     * 
     * @param userId 用户ID
     * @return 企业ID列表
     */
    List<Long> listCompanyIdsByUserId(Long userId);
    
    /**
     * 根据企业ID查询用户ID列表
     * 
     * @param companyId 企业ID
     * @return 用户ID列表
     */
    List<Long> listUserIdsByCompanyId(Long companyId);
    
    /**
     * 根据用户ID查询当前在职的企业关联列表
     * 
     * @param userId 用户ID
     * @return 企业关联列表
     */
    List<UserCompanyEntity> listCurrentByUserId(Long userId);
    
    /**
     * 根据用户ID和关系类型查询企业关联列表
     * 
     * @param userId 用户ID
     * @param relationshipType 关系类型
     * @return 企业关联列表
     */
    List<UserCompanyEntity> listByUserIdAndRelationshipType(Long userId, Integer relationshipType);
}

