package com.szu.alumni.component.repository.dao.score;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.score.request.ScoreRulePagesRequest;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;

import java.util.List;

/**
 * 积分规则表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface ScoreRuleDao extends IService<ScoreRuleEntity> {

    /**
     * 获取积分获取配置分页
     *
     * @param request 分页查询条件
     * @return 分页结果
     */
    Page<ScoreRuleEntity> getPages(ScoreRulePagesRequest  request);
    
    /**
     * 根据行为标识查询积分规则
     * 
     * @param actionCode 行为标识
     * @return 积分规则实体
     */
    ScoreRuleEntity getByActionCode(String actionCode);

    /**
     * 根据行为标识查询启用状态的积分规则
     *
     * @param actionCode 行为标识
     * @return 启用状态的积分规则
     */
    ScoreRuleEntity getEnabledByActionCode(String actionCode);
    
    /**
     * 查询所有启用的积分规则
     * 
     * @return 积分规则列表
     */
    List<ScoreRuleEntity> listEnabled();
    
    /**
     * 根据状态查询积分规则
     * 
     * @param status 状态
     * @return 积分规则列表
     */
    List<ScoreRuleEntity> listByStatus(Integer status);
    
    /**
     * 根据限制类型查询积分规则
     * 
     * @param limitType 限制类型
     * @return 积分规则列表
     */
    List<ScoreRuleEntity> listByLimitType(Integer limitType);
}
