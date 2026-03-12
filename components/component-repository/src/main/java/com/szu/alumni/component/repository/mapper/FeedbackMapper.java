package com.szu.alumni.component.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.szu.alumni.component.common.entity.feedback.FeedbackEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 用户反馈 Mapper 接口
 * 提供用户反馈数据的数据库操作
 *
 * @author SmartAlumniRecord
 */
@Mapper
public interface FeedbackMapper extends BaseMapper<FeedbackEntity>{

    /**
     * 更新反馈状态
     *
     * @param feedbackId 反馈 ID
     * @param status 新状态
     * @return 影响行数
     */
    @Update("UPDATE tb_feedback SET status = #{status} WHERE id = #{feedbackId}")
    int updateStatus(@Param("feedbackId") Long feedbackId, @Param("status") Integer status);

    /**
     * 更新星标状态
     *
     * @param feedbackId 反馈 ID
     * @param star 星标状态（0-否，1-是）
     * @return 影响行数
     */
    @Update("UPDATE tb_feedback SET star = #{star} WHERE id = #{feedbackId}")
    int updateStar(@Param("feedbackId") Long feedbackId, @Param("star") Integer star);

    /**
     * 更新回复内容
     *
     * @param feedbackId 反馈 ID
     * @param reply 回复内容
     * @return 影响行数
     */
    @Update("UPDATE tb_feedback SET reply = #{reply} WHERE id = #{feedbackId}")
    int updateReply(@Param("feedbackId") Long feedbackId, @Param("reply") String reply);

}
