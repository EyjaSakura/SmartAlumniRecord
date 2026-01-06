package com.szu.alumni.application.community.util;

import com.szu.alumni.application.community.config.HotScoreProperties;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/5 14:37
 */
@Component
@AllArgsConstructor
public class HotScoreUtil {

    private final HotScoreProperties props;

    /**
     * 初始化帖子热度
     * @return 初始热度
     */
    public double initHotScore() {
        return props.getInitialScore();
    }

    /**
     * 计算帖子热度
     *
     * @param likeCount   点赞数
     * @param replyCount  回复数
     * @param createdAt   创建时间
     * @return 热度值
     */
    public double calculateHotScore(int likeCount, int replyCount, LocalDateTime createdAt) {
        // 新评论保护
        Duration duration = Duration.between(createdAt, LocalDateTime.now());
        if (duration.toMinutes() < props.getNewBonusMinutes()) {
            return (likeCount * props.getLikeWeight() + replyCount * props.getReplyWeight()) * props.getNewBonus();
        }

        // 正常衰减
        long hours = duration.toHours();
        double timeDecay = Math.exp(-hours / (double) props.getHalfLifeHours());
        return (likeCount * props.getLikeWeight() + replyCount * props.getReplyWeight()) * timeDecay;
    }
}