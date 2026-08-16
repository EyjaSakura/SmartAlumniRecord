package com.szu.alumni.application.auth.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.auth.service.IdentityAuthService;
import com.szu.alumni.application.auth.service.UserRoleService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.auth.service.TokenService;
import com.szu.alumni.component.auth.service.score.ScoreRuntimeService;
import com.szu.alumni.component.common.constant.AlumniIdentity;
import com.szu.alumni.component.common.constant.AuthRequestStatus;
import com.szu.alumni.component.common.constant.UserAuthStatus;
import com.szu.alumni.component.common.dto.auth.QueryIdentityRequestDto;
import com.szu.alumni.component.common.dto.auth.request.AuthRequestHandlerRequest;
import com.szu.alumni.component.common.dto.auth.request.AuthRequestsPageRequest;
import com.szu.alumni.component.common.dto.auth.request.IdentityAuthSubmitRequest;
import com.szu.alumni.component.common.dto.auth.response.AuthRequestPageResponse;
import com.szu.alumni.component.common.dto.auth.response.IdentityAuthRequestResponse;
import com.szu.alumni.component.common.dto.auth.response.IdentityAuthResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.auth.AuthRequestEntity;
import com.szu.alumni.component.common.entity.auth.UserAuthEntity;
import com.szu.alumni.component.common.entity.member.InviteRecordEntity;
import com.szu.alumni.component.common.entity.member.MemberEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.RoleEnum;
import com.szu.alumni.component.repository.dao.auth.AuthRequestDao;
import com.szu.alumni.component.repository.dao.auth.UserAuthDao;
import com.szu.alumni.component.repository.dao.member.InviteRecordDao;
import com.szu.alumni.component.repository.dao.member.MemberDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 11:01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityAuthServiceImpl implements IdentityAuthService {

    /** 邀请人成功邀请奖励 actionCode（与积分规则管理配置保持一致） */
    private static final String INVITE_SUCCESS_ACTION_CODE = "invite_success";
    /** 被邀请人认证通过奖励 actionCode（与积分规则管理配置保持一致） */
    private static final String INVITEE_REWARD_ACTION_CODE = "invitee_reward";

    private final UserDao userDao;
    private final UserAuthDao userAuthDao;
    private final AuthRequestDao authRequestDao;
    private final TokenService tokenService;
    private final UserRoleService userRoleService;
    private final MemberDao memberDao;
    private final InviteRecordDao inviteRecordDao;
    private final ScoreRuntimeService scoreRuntimeService;

    /**
     * 获取用户认证状态
     *
     * @return 认证状态响应
     */
    @Override
    public IdentityAuthResponse getIdentityAuth() {
        Long userId = UserContextHolder.getUserId();
        IdentityAuthResponse identityAuthResponse = null;
        log.debug("获取用户{}认证状态", userId);
        UserAuthEntity userAuthEntity = userAuthDao.getByUserId(userId);
        List<IdentityAuthRequestResponse> requests = null;
        if (userAuthEntity == null) {
            userAuthEntity = UserAuthEntity.builder()
                    .userId(userId)
                    .authStatus(UserAuthStatus.UNVERIFIED.getCode())
                    .attemptCount(0)
                    .maxAttempts(3)
                    .build();
            userAuthDao.save(userAuthEntity);
        } else {
            log.debug("获取用户{}已存在的认证请求", userId);
            List<AuthRequestEntity> authRequestListByUserId = authRequestDao.getAuthRequestListByUserId(userId);
            // 有存在的认证请求
            if(!authRequestListByUserId.isEmpty()){
                requests = authRequestListByUserId.stream().map(request ->
                        IdentityAuthRequestResponse
                                .builder()
                                .id(request.getId())
                                .userId(request.getUserId())
                                .status(request.getStatus())
                                .identity(request.getIdentity())
                                .info(request.getInfo())
                                .rejectReason(request.getRejectReason())
                                .reviewedTime(request.getReviewedTime())
                                .build()
                ).toList();
            }
        }
        // 认证状态响应
        identityAuthResponse = IdentityAuthResponse
                .builder()
                .userId(userAuthEntity.getUserId())
                .authStatus(userAuthEntity.getAuthStatus())
                .attemptCount(userAuthEntity.getAttemptCount())
                .maxAttempts(userAuthEntity.getMaxAttempts())
                .currentRequestId(userAuthEntity.getCurrentRequestId())
                .verifiedTime(userAuthEntity.getVerifiedTime())
                .requests(requests)
                .build();
        return identityAuthResponse;
    }

    /**
     * 提交认证请求
     *
     * @param request 认证请求
     * @return 提交结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean submitIdentityAuth(IdentityAuthSubmitRequest request) {
        // 校验用户认证状态
        Long userId = UserContextHolder.getUserId();
        log.debug("用户{}提交认证请求", userId);
        UserAuthEntity userAuth = userAuthDao.getByUserId(userId);
        AssertUtil.notNull(userAuth,"用户认证信息不存在");

        // 认证状态校验
        AssertUtil.isTrue(userAuth.getAuthStatus().equals(UserAuthStatus.UNVERIFIED.getCode()),"用户已通过认证或认证请求正在处理中");
        // 认证次数校验
        AssertUtil.isTrue(userAuth.getAttemptCount() + 1 <= userAuth.getMaxAttempts(),"认证请求次数已超过最大限制 请联系客服");

        // 校验邀请码（如果提供）
        if (StrUtil.isNotBlank(request.getInviteCode())) {
            validateInviteCode(request.getInviteCode(), userId);
        }

        // 认证请求保存
        AuthRequestEntity authRequest = AuthRequestEntity
                .builder()
                .userId(userId)
                .status(UserAuthStatus.PENDING.getCode())
                .identity(request.getIdentity())
                .info(request.getInfo())
                .inviteCode(request.getInviteCode())
                .build();
        AssertUtil.isTrue(authRequestDao.save(authRequest),"认证请求提交失败");

        // 认证状态信息更新
        userAuth.setAuthStatus(UserAuthStatus.PENDING.getCode())
                .setAttemptCount(userAuth.getAttemptCount() + 1)
                .setCurrentRequestId(authRequest.getId());
        AssertUtil.isTrue(userAuthDao.updateById(userAuth),"认证状态信息更新失败");
        return true;
    }

    /**
     * 管理端
     * 分页查询用户认证请求
     *
     * @param request 分页请求
     * @return 分页结果
     */
    @Override
    public PageResult<AuthRequestPageResponse> getIdentityAuthRequestsPage(AuthRequestsPageRequest request) {
        List<Long> listId = null;
        // 1. 根据姓名查询userId（原有逻辑）
        if (StrUtil.isNotBlank(request.getName())) {
            List<UserEntity> listByRealName = userDao.getListByRealName(request.getName());
            if (!listByRealName.isEmpty()) {
                listId = listByRealName.stream().map(UserEntity::getId).toList();
            }
        }

        // 2. 构建查询DTO并分页查询认证请求
        QueryIdentityRequestDto dto = QueryIdentityRequestDto
                .builder()
                .userIds(listId)
                .status(request.getStatus())
                .identity(request.getIdentity())
                .current(request.getCurrent())
                .size(request.getSize())
                .build();

        Page<AuthRequestEntity> authRequestsPage = authRequestDao.getAuthRequestsPage(dto);
        List<AuthRequestEntity> authRequestList = authRequestsPage.getRecords();

        // 3. 批量查询用户信息（核心优化点）
        Map<Long, UserEntity> userMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(authRequestList)) {
            // 收集所有需要查询的userId
            List<Long> userIds = authRequestList.stream()
                    .map(AuthRequestEntity::getUserId)
                    .filter(Objects::nonNull) // 过滤null的userId，避免无效查询
                    .toList();

            // 批量查询用户信息并放入Map（key: userId, value: UserEntity）
            if (!CollectionUtils.isEmpty(userIds)) {
                List<UserEntity> userList = userDao.getListByIds(userIds);
                if (!CollectionUtils.isEmpty(userList)) {
                    userMap = userList.stream()
                            .collect(Collectors.toMap(UserEntity::getId, user -> user));
                }
            }
        }

        final Map<Long, UserEntity> finalUserMap = userMap;

        // 4. 转换为响应VO（使用批量查询的用户信息，避免NPE）
        List<AuthRequestPageResponse> responseList = authRequestList.stream()
                .map(authRequest -> {
                    // 从Map中获取用户信息，避免每次查询DB，同时处理null
                    UserEntity user = finalUserMap.get(authRequest.getUserId());
                    if (user == null) {
                        return null;
                    }

                    return AuthRequestPageResponse
                            .builder()
                            .id(authRequest.getId())
                            .userId(authRequest.getUserId())
                            .status(authRequest.getStatus())
                            .identity(authRequest.getIdentity())
                            .realName(user.getRealName())
                            .gender(user.getGender())
                            .phone(user.getPhone())
                            .info(authRequest.getInfo())
                            .rejectReason(authRequest.getRejectReason())
                            .reviewedTime(authRequest.getReviewedTime())
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 5. 构建分页结果返回
        return new PageResult<>(
                responseList,
                authRequestsPage.getTotal(),
                authRequestsPage.getCurrent(),
                authRequestsPage.getSize(),
                authRequestsPage.getPages()
        );
    }


    /**
     * 管理端
     * 进行用户认证请求处理
     *
     * @param request 处理请求
     * @return 处理结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Log(module = "用户认证管理", action = "审核", description = "处理认证请求")
    public Boolean handleIdentityAuthRequest(AuthRequestHandlerRequest request) {
        AuthRequestEntity authRequest = authRequestDao.getById(request.getId());
        AssertUtil.notNull(authRequest,"认证请求不存在");
        authRequest.setStatus(request.getResult())
                .setRejectReason(request.getRejectReason())
                .setReviewerId(UserContextHolder.getUserId())
                .setReviewedTime(LocalDateTime.now());
        // 更新认证请求处理结果
        Long userId = authRequest.getUserId();
        log.debug("处理用户{}认证请求{}", userId, authRequest);
        AssertUtil.isTrue(authRequestDao.updateById(authRequest),"更新认证请求处理结果失败");
        // 更新用户认证状态
        UserAuthEntity userAuth = userAuthDao.getByUserId(userId);
        userAuth.setAuthStatus(convertAuthStatus(authRequest.getStatus()))
                .setCurrentRequestId(0L)
                .setVerifiedTime(authRequest.getStatus().equals(AuthRequestStatus.APPROVED.getCode())?LocalDateTime.now():null);
        AssertUtil.isTrue(userAuthDao.updateById(userAuth),"更新用户认证状态失败");
        // 通过认证更新用户身份 赋予角色
        if(authRequest.getStatus().equals(AuthRequestStatus.APPROVED.getCode())){
            AssertUtil.isTrue(userDao.updateIdentity(userId, authRequest.getIdentity()), "更新用户身份失败");
            // 赋予角色
            AssertUtil.isTrue(userRoleService.assignRole(userId, convertIdentityToRole(authRequest.getIdentity())), "赋予角色失败");
            // 处理邀请关系
            handleInviteRelationship(authRequest);
        }
        // 登录态重置
        tokenService.forceLogout(userId);
        return true;
    }

    /**
     * 认证状态转换
     * @param authRequestStatus 认证请求处理结果
     * @return 认证状态
     */
    private String convertAuthStatus(String authRequestStatus) {
        if (authRequestStatus.equals("APPROVED")) {
            return UserAuthStatus.VERIFIED.getCode();
        }
        return UserAuthStatus.UNVERIFIED.getCode();
    }

    private String convertIdentityToRole(Integer identity) {
        if(identity.equals(AlumniIdentity.STUDENT.getValue())){
            return RoleEnum.STUDENT.getRoleCode();
        }else if (identity.equals(AlumniIdentity.TEACHER.getValue())){
            return RoleEnum.TEACHER.getRoleCode();
        }else{
            return RoleEnum.ALUMNI.getRoleCode();
        }
    }

    private void validateInviteCode(String inviteCode, Long userId) {
        com.szu.alumni.component.common.entity.member.MemberEntity inviterMember = memberDao.getOneByInviteCode(inviteCode);
        AssertUtil.notNull(inviterMember, "邀请码不存在");
        AssertUtil.isTrue(!inviterMember.getUserId().equals(userId), "不能使用自己的邀请码");
    }

    private void handleInviteRelationship(AuthRequestEntity authRequest) {
        Long userId = authRequest.getUserId();
        String inviteCode = authRequest.getInviteCode();

        if (StrUtil.isBlank(inviteCode)) {
            createMemberWithoutInviter(userId);
            return;
        }

        MemberEntity inviterMember = memberDao.getOneByInviteCode(inviteCode);
        if (inviterMember == null) {
            createMemberWithoutInviter(userId);
            return;
        }

        Long inviterId = inviterMember.getUserId();

        boolean hasInviteRecord = inviteRecordDao.existsByInviteeUserId(userId);
        if (!hasInviteRecord) {
            InviteRecordEntity inviteRecord = com.szu.alumni.component.common.entity.member.InviteRecordEntity
                    .builder()
                    .inviterUserId(inviterId)
                    .inviteeUserId(userId)
                    .useInviteCode(inviteCode)
                    .build();
            inviteRecordDao.save(inviteRecord);

            memberDao.increaseInviteNum(inviterId);

            updateMemberLevel(inviterId);

            Long relationId = inviteRecord.getId() == null ? 0L : inviteRecord.getId();
            grantInviteScore(inviterId, INVITE_SUCCESS_ACTION_CODE, relationId, "邀请成功奖励");
            grantInviteScore(userId, INVITEE_REWARD_ACTION_CODE, relationId, "被邀请认证通过奖励");
        }

        MemberEntity member = memberDao.getOneByUserId(userId);
        if (member == null) {
            member = MemberEntity
                    .builder()
                    .userId(userId)
                    .inviteCode(generateInviteCode())
                    .inviterId(inviterId)
                    .inviteNum(0)
                    .memberLevel(0)
                    .build();
            memberDao.save(member);
        } else if (member.getInviterId() == null || member.getInviterId() == 0) {
            member.setInviterId(inviterId);
            memberDao.updateById(member);
        }
    }

    /**
     * 发放邀请相关积分。
     * 直接调用 ScoreRuntimeService，不依赖 @ScoreOperation（审核操作者是管理员，且需同时给两人加分）。
     * 规则未配置或发放失败不阻断认证审核主流程。
     */
    private void grantInviteScore(Long userId, String actionCode, Long relationId, String remark) {
        try {
            var rule = scoreRuntimeService.getEnabledRule(actionCode);
            if (rule == null) {
                log.info("未配置启用的邀请积分规则，跳过发放: userId={}, actionCode={}", userId, actionCode);
                return;
            }
            scoreRuntimeService.applyScoreChange(userId, rule, relationId, remark);
        } catch (Exception e) {
            log.error("邀请积分发放失败: userId={}, actionCode={}, relationId={}", userId, actionCode, relationId, e);
        }
    }

    private void createMemberWithoutInviter(Long userId) {
        MemberEntity member = memberDao.getOneByUserId(userId);
        if (member == null) {
            member = com.szu.alumni.component.common.entity.member.MemberEntity
                    .builder()
                    .userId(userId)
                    .inviteCode(generateInviteCode())
                    .inviterId(0L)
                    .inviteNum(0)
                    .memberLevel(0)
                    .build();
            memberDao.save(member);
        }
    }

    private String generateInviteCode() {
        String code;
        do {
            code = "INV" + RandomUtil.randomString(13);
        } while (memberDao.getOneByInviteCode(code) != null);
        return code;
    }

    private void updateMemberLevel(Long userId) {
        MemberEntity member = memberDao.getOneByUserId(userId);
        if (member == null) {
            return;
        }

        int inviteNum = member.getInviteNum();
        int newLevel = calculateMemberLevel(inviteNum);

        if (newLevel != member.getMemberLevel()) {
            member.setMemberLevel(newLevel);
            memberDao.updateById(member);
            log.info("用户{}邀请人数{}，会员等级从{}升级到{}", userId, inviteNum, member.getMemberLevel(), newLevel);
        }
    }

    private int calculateMemberLevel(int inviteNum) {
        if (inviteNum >= 20) {
            return 20;
        } else if (inviteNum >= 10) {
            return 10;
        } else if (inviteNum >= 5) {
            return 5;
        } else if (inviteNum >= 3) {
            return 3;
        }
        return 0;
    }
}
