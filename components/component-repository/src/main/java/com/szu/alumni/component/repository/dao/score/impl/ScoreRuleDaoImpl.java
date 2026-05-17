package com.szu.alumni.component.repository.dao.score.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.score.request.ScoreRulePagesRequest;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import com.szu.alumni.component.repository.dao.score.ScoreRuleDao;
import com.szu.alumni.component.repository.mapper.ScoreRuleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 积分规则表的数据库访问接口实现
 * 
 * @author SmartAlumniRecord
 */
@Service
public class ScoreRuleDaoImpl extends ServiceImpl<ScoreRuleMapper, ScoreRuleEntity> implements ScoreRuleDao {

    /**
     * 获取积分获取配置分页
     *
     * @param request 分页查询条件
     * @return 分页结果
     */
    @Override
    public Page<ScoreRuleEntity> getPages(ScoreRulePagesRequest request) {
        return lambdaQuery()
                .eq(request.getStatus() != null, ScoreRuleEntity::getStatus, request.getStatus())
                .eq(request.getLimitType() != null, ScoreRuleEntity::getLimitType, request.getLimitType())
                .like(StrUtil.isNotBlank(request.getActionName()), ScoreRuleEntity::getActionName, request.getActionName())
                .orderByAsc(ScoreRuleEntity::getSort)
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    @Override
    public ScoreRuleEntity getByActionCode(String actionCode) {
        return lambdaQuery()
                .eq(ScoreRuleEntity::getActionCode, actionCode)
                .one();
    }

    @Override
    public ScoreRuleEntity getEnabledByActionCode(String actionCode) {
        return lambdaQuery()
                .eq(ScoreRuleEntity::getActionCode, actionCode)
                .eq(ScoreRuleEntity::getStatus, 1)
                .one();
    }
    
    @Override
    public List<ScoreRuleEntity> listEnabled() {
        return lambdaQuery()
                .eq(ScoreRuleEntity::getStatus, 1)
                .orderByAsc(ScoreRuleEntity::getSort)
                .list();
    }
    
    @Override
    public List<ScoreRuleEntity> listByStatus(Integer status) {
        return lambdaQuery()
                .eq(ScoreRuleEntity::getStatus, status)
                .orderByAsc(ScoreRuleEntity::getSort)
                .list();
    }
    
    @Override
    public List<ScoreRuleEntity> listByLimitType(Integer limitType) {
        return lambdaQuery()
                .eq(ScoreRuleEntity::getLimitType, limitType)
                .orderByAsc(ScoreRuleEntity::getSort)
                .list();
    }
}
