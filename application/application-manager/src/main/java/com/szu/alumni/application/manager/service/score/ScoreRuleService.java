package com.szu.alumni.application.manager.service.score;

import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.CreateScoreRuleRequest;
import com.szu.alumni.component.common.dto.score.request.ScoreRulePagesRequest;
import com.szu.alumni.component.common.dto.score.request.UpdateScoreRuleRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreRuleDictResponse;
import com.szu.alumni.component.common.dto.score.response.ScoreRulePageResponse;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;

import java.util.List;
import java.util.Map;

/**
 * 积分规则服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface ScoreRuleService {
    
    /**
     * 获取积分获取配置分页
     * 
     * @param request 分页查询条件
     * @return 分页结果
     */
    PageResult<ScoreRulePageResponse> getScoreRulePages(ScoreRulePagesRequest request);
    
    /**
     * 根据 ID 获取积分规则
     * 
     * @param id 积分规则 ID
     * @return 积分规则实体
     */
    ScoreRuleEntity getScoreRuleById(Long id);
    
    /**
     * 获取所有启用的积分规则
     * 
     * @return 积分规则列表
     */
    List<ScoreRuleEntity> listEnabled();
    
    /**
     * 获取所有积分规则字典（标识 - 名称映射）
     * 
     * @return 积分规则字典列表
     */
    List<ScoreRuleDictResponse> getScoreRuleDict();
    
    /**
     * 保存积分规则
     * 
     * @param request 创建积分规则请求
     * @return 是否成功
     */
    boolean saveScoreRule(CreateScoreRuleRequest request);
    
    /**
     * 更新积分规则
     * 
     * @param request 更新积分规则请求
     * @return 是否成功
     */
    boolean updateScoreRule(UpdateScoreRuleRequest request);
    
    /**
     * 删除积分规则
     * 
     * @param id 积分规则 ID
     * @return 是否成功
     */
    boolean deleteScoreRule(Long id);
}
