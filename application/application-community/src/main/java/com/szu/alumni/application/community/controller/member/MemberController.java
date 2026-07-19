package com.szu.alumni.application.community.controller.member;

import com.szu.alumni.application.community.service.MemberService;
import com.szu.alumni.component.common.dto.member.response.MemberResponse;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 会员信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/community/member")
@RequiredArgsConstructor
@Tag(name = "会员管理", description = "会员信息相关接口")
public class MemberController {

    private final MemberService memberService;

    /**
     * 获取当前用户的会员信息
     * @return 会员信息
     */
    @GetMapping("")
    @Operation(summary = "获取会员信息", description = "小程序端查询自己的会员信息")
    public Result<MemberResponse> getMemberInfo() {
        Long userId = UserContextHolder.getUserId();
        log.info("用户查询会员信息：userId={}", userId);
        MemberResponse memberInfo = memberService.getMemberInfo(userId);
        return Result.success(memberInfo);
    }
}