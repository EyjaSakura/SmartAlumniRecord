package com.szu.alumni.application.community.strategy.post;

import com.szu.alumni.component.common.enums.PostHeadEnum;

/**
 * 帖子执行器
 */
public interface PostExecutor {

    /**
     *  标识
     */
    PostHeadEnum getPostHead();

    /**
     *  查询帖子详情
     */

}
