package com.szu.alumni.application.community.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/5 14:34
 */
@Component
@ConfigurationProperties(prefix = "hot-score")
@Data
public class HotScoreProperties {

    private int likeWeight;      // 点赞权重

    private int replyWeight;      // 回复权重

    private int halfLifeHours;   // 半衰期（小时）

    private int initialScore;   // 初始分数

    private double newBonus;    // 新评论加成系数

    private int newBonusMinutes; // 新评论保护时长（分钟）
}