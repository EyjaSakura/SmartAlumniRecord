package com.szu.alumni.application.community.service.card;

import com.szu.alumni.component.common.dto.card.response.CardResponse;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 16:13
 */
public interface CardService {
    /**
     * 获取名片
     * @param userId 用户ID
     * @return 名片
     */
    CardResponse getCard(Long userId);
}
