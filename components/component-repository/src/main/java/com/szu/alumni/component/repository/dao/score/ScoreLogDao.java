package com.szu.alumni.component.repository.dao.score;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分流水表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface ScoreLogDao extends IService<ScoreLogEntity> {

    /**
     * 分页查询积分流水（管理员）
     *
     * @param request 查询条件
     * @return 分页结果
     */
    Page<ScoreLogEntity> pageScoreLogs(ScoreLogPagesRequest request,Long userId);


}
