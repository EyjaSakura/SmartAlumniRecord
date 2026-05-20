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
    Page<ScoreLogEntity> pageScoreLogs(ScoreLogPagesRequest request, List<Long> userIds);

    /**
     * 分页查询个人积分流水（用户）
     *
     * @param request 积分流水查询参数
     * @return 分页结果
     */
    Page<ScoreLogEntity> pageUserScoreLogs (ScoreLogPagesRequest request, Long userId);

    /**
     * 统计用户在指定时间范围内的指定行为积分流水数量
     *
     * @param userId 用户ID
     * @param actionCode 行为标识
     * @param start 开始时间
     * @param end 结束时间
     * @return 流水数量
     */
    long countByUserActionAndTimeRange(Long userId, String actionCode, LocalDateTime start, LocalDateTime end);

    /**
     * 统计用户历史上某个行为的积分流水数量
     *
     * @param userId 用户ID
     * @param actionCode 行为标识
     * @return 流水数量
     */
    long countByUserAndAction(Long userId, String actionCode);

}
