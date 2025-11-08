package com.szu.alumni.component.repository.dao.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.relation.UserClassEntity;

import java.util.List;

/**
 * 用户班级关联表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserClassDao extends IService<UserClassEntity> {
    
    /**
     * 根据用户ID查询班级ID列表
     * 
     * @param userId 用户ID
     * @return 班级ID列表
     */
    List<Long> listClassIdsByUserId(Long userId);
    
    /**
     * 根据班级ID查询已通过审核的用户ID列表
     * 
     * @param classId 班级ID
     * @return 用户ID列表
     */
    List<Long> listUserIdsByClassId(Long classId);
    
    /**
     * 根据班级ID和审核状态查询用户班级关联列表
     * 
     * @param classId 班级ID
     * @param verifyStatus 审核状态
     * @return 用户班级关联列表
     */
    List<UserClassEntity> listByClassIdAndVerifyStatus(Long classId, Integer verifyStatus);
}

