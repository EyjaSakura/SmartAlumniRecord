package com.szu.alumni.component.common.dto.score.request;

/**
 * 积分切面参数扩展接口
 * 业务请求对象可实现该接口，让切面读取用户ID、关联业务ID和备注信息。
 *
 * @author SmartAlumniRecord
 */
public interface ScoreOperationParam {

    /**
     * 获取积分归属用户ID
     * 返回 null 时，切面默认使用当前登录用户ID。
     *
     * @return 积分归属用户ID
     */
    default Long getScoreUserId() {
        return null;
    }

    /**
     * 获取积分关联业务ID
     * 返回 null 时，切面默认使用 0。
     *
     * @return 关联业务ID
     */
    default Long getScoreRelationId() {
        return 0L;
    }

    /**
     * 获取积分变更备注
     * 返回 null 时，切面会生成默认备注。
     *
     * @return 积分备注
     */
    default String getScoreRemark() {
        return null;
    }
}

