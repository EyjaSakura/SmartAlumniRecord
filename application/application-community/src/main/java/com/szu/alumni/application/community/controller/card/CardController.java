package com.szu.alumni.application.community.controller.card;

import com.szu.alumni.application.community.service.card.CardService;
import com.szu.alumni.component.common.dto.card.response.CardResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 16:12
 */

@Slf4j
@RestController
@RequestMapping("/community/card")
@RequiredArgsConstructor
@Tag(name = "名片控制器", description = "名片相关接口")
public class CardController {

    private final CardService cardService;

    @GetMapping("/{userId}")
    public Result<CardResponse> getCard(@PathVariable Long userId) {
        return Result.success(cardService.getCard(userId));
    }
}
