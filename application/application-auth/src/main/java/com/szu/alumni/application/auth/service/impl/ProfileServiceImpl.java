package com.szu.alumni.application.auth.service.impl;

import cn.hutool.Hutool;
import com.szu.alumni.application.auth.service.ProfileService;
import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.aop.annotation.ScoreOperation;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.company.request.CreateCompanyInfoRequest;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.profile.request.UpdateProfileRequest;
import com.szu.alumni.component.common.dto.profile.response.ProfileResponse;
import com.szu.alumni.component.common.dto.user.response.UserInfoResponse;
import com.szu.alumni.component.common.entity.user.UserAvatarAuditEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.entity.wechat.WechatAsyncCheckEntity;
import com.szu.alumni.component.common.enums.AvatarAuditStatus;
import com.szu.alumni.component.common.enums.WechatCheckEnum;
import com.szu.alumni.component.common.enums.WechatCheckStatusEnum;
import com.szu.alumni.component.feign.client.community.CompanyInfoClient;
import com.szu.alumni.component.feign.client.community.LocationClient;
import com.szu.alumni.component.feign.client.manager.AlumniClient;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.user.UserAvatarAuditDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.repository.dao.wechat.WechatAsyncCheckDao;
import com.szu.alumni.component.wx.model.MediaType;
import com.szu.alumni.component.wx.model.SecurityScene;
import com.szu.alumni.component.wx.service.WxContentSecurityService;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.exception.BaseException;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import feign.FeignException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserDao userDao;
    private final UserAlumniDao userAlumniDao;
    private final UserAvatarAuditDao userAvatarAuditDao;
    private final WechatAsyncCheckDao wechatAsyncCheckDao;
    private final UserService userService;
    private final WxContentSecurityService wxContentSecurityService;
    private final AlumniClient alumniClient;
    private final LocationClient locationClient;
    private final CompanyInfoClient companyInfoClient;

    // 添加自注入
    @Lazy
    @Resource
    private ProfileService self;  // 注入的是代理对象


    /**
     * 获取个人资料
     * 用户资料 + 校友信息
     * @return 个人资料
     */
    @Override
    public ProfileResponse getProfile(Long userId) {
        UserInfoResponse userInfo = userService.getUserInfoById(userId);
        // 获取校友档案id
        List<Long> alumniIds = userAlumniDao.selectAlumniIdsByUserId(userId);

        List<AlumniPageResponse> alumniList = new ArrayList<>();
        if (alumniIds != null && !alumniIds.isEmpty()){
            try {
                Result<List<AlumniPageResponse>> result = alumniClient.getAlumniListByIds(alumniIds);
                if (result != null && result.isSuccess()) {
                    alumniList = result.getData();
                } else {
                    log.warn("获取校友信息失败，userId: {}, alumniIds: {}, 原因：{}", userId, alumniIds, 
                             result != null ? result.getMessage() : "unknown error");
                }
            } catch (BaseException e) {
                log.error("校友服务不可用，userId: {}, alumniIds: {}, 错误：{}", userId, alumniIds, e.getMessage(), e);
                alumniList = Collections.emptyList();
            } catch (Exception e) {
                log.error("获取校友信息异常，userId: {}, alumniIds: {},错误：{}", userId, alumniIds, e.getMessage(), e);
                alumniList = Collections.emptyList();
            }
        }
        // 获取头像审核情况
        UserAvatarAuditEntity userAvatarAudit = userAvatarAuditDao.getByUserId(userId);

        return ProfileResponse.builder()
                .userInfo(userInfo)
                .alumniInfos(alumniList)
                .avatarAudit(userAvatarAudit)
                .build();
    }


    @Override
    public Boolean updateProfile(UpdateProfileRequest request) {
        // 获取当前用户 ID
        Long userId = UserContextHolder.getUserId();
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);
        
        // 格式检测
        validateEmail(request.getEmail());
        validatePhone(request.getPhone());
        validateQq(request.getQq());
        validateWechat(request.getWechat());
        
        // 拼接文本内容进行微信内容安全检测
        String contentForSecurityCheck = buildSecurityCheckContent(request);
        if (contentForSecurityCheck != null && !contentForSecurityCheck.isBlank()) {
            Integer checkResult = wxContentSecurityService.checkTextSecurity(contentForSecurityCheck, SecurityScene.PROFILE.getCode(), user.getWxOpenid());
            AssertUtil.isTrue(checkResult == 1, ResultCode.TEXT_CONTENT_NOT_SAFE);
        }
        
        user = UserEntity.builder()
                .nickname(request.getNickname())
                .email(request.getEmail())
                .phone(request.getPhone())
                .gender(request.getGender())
                .realName(request.getRealName())
                .companyName(request.getCompanyName())
                .jobTitle(request.getJobTitle())
                .industry(request.getIndustry())
                .bio(request.getBio())
                .birthday(request.getBirthday())
                .qq(request.getQq())
                .wechat(request.getWechat())
                .build();
        user.setId(userId);
        boolean userSave = userDao.updateById(user);
        AssertUtil.isTrue(userSave, "更新用户信息失败");
        if(request.getLocationUpdateRequest() != null){
            Result<Void> response = locationClient.updateLocation(request.getLocationUpdateRequest());
            AssertUtil.isTrue(response.isSuccess(), response.getMessage());
        }
        // 添加公司信息
        if (request.getCompanyName() != null){
            companyInfoClient.addCompanyInfo(new CreateCompanyInfoRequest(request.getCompanyName()));
            self.companyInfoCompleteScore();
        }
        return true;
    }

    /**
     * 公司信息完善积分获取
     */
    @ScoreOperation("company_complete")
    public void companyInfoCompleteScore(){}

    /**
     * 验证邮箱格式
     */
    private void validateEmail(String email) {
        if (email != null && !email.isBlank()) {
            String regex = "^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$";
            if (!email.matches(regex)) {
                throw new BusinessException("邮箱格式不正确");
            }
        }
    }
    
    /**
     * 验证手机号格式
     */
    private void validatePhone(String phone) {
        if (phone != null && !phone.isBlank()) {
            String regex = "^1[3-9]\\d{9}$";
            if (!phone.matches(regex)) {
                throw new BusinessException("手机号格式不正确");
            }
        }
    }
    
    /**
     * 验证 QQ 号格式
     */
    private void validateQq(String qq) {
        if (qq != null && !qq.isBlank()) {
            String regex = "^[1-9]\\d{4,9}$";
            if (!qq.matches(regex)) {
                throw new BusinessException("QQ 号格式不正确");
            }
        }
    }
    
    /**
     * 验证微信号格式
     */
    private void validateWechat(String wechat) {
        if (wechat != null && !wechat.isBlank()) {
            String regex = "^[a-zA-Z][a-zA-Z0-9_-]{5,19}$";
            if (!wechat.matches(regex)) {
                throw new BusinessException("微信号格式不正确");
            }
        }
    }
    
    /**
     * 拼接用于内容安全检测的文本
     */
    private String buildSecurityCheckContent(UpdateProfileRequest request) {
        StringBuilder content = new StringBuilder();
        
        if (request.getNickname() != null && !request.getNickname().isBlank()) {
            content.append("昵称：").append(request.getNickname()).append("; ");
        }
        if (request.getRealName() != null && !request.getRealName().isBlank()) {
            content.append("真实姓名：").append(request.getRealName()).append("; ");
        }
        if (request.getCompanyName() != null && !request.getCompanyName().isBlank()) {
            content.append("公司名称：").append(request.getCompanyName()).append("; ");
        }
        if (request.getJobTitle() != null && !request.getJobTitle().isBlank()) {
            content.append("职位：").append(request.getJobTitle()).append("; ");
        }
        if (request.getIndustry() != null && !request.getIndustry().isBlank()) {
            content.append("行业：").append(request.getIndustry()).append("; ");
        }
        if (request.getBio() != null && !request.getBio().isBlank()) {
            content.append("个人简介：").append(request.getBio()).append("; ");
        }
        
        return content.length() > 0 ? content.toString() : null;
    }

    /**
     * 提交修改头像
     * 多媒体内容安全识别(异步)
     *
     * @param avatar 头像url
     * @return 提交结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateAvatar(String avatar) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        UserEntity user = userDao.getById(userId);
        // 查找头像审核记录
        UserAvatarAuditEntity auditEntity = userAvatarAuditDao.getByUserId(userId);
        if (auditEntity != null) {
            AssertUtil.notEquals(auditEntity.getStatus(), AvatarAuditStatus.PENDING.getValue(), "上传的头像审核中，请勿重复提交");

            // 更新新的记录
            auditEntity.setTempAvatar(avatar)
                    .setStatus(AvatarAuditStatus.PENDING.getValue())
                    .setClosed(0);
        }else {
            // 新增记录
            auditEntity = UserAvatarAuditEntity.builder()
                    .userId(userId)
                    .tempAvatar(avatar)
                    .status(AvatarAuditStatus.PENDING.getValue())
                    .closed(0)
                    .build();
        }
        // 微信媒体内容安全识别(异步)
        String traceId = wxContentSecurityService.checkMediaSecurityAsync(avatar, MediaType.IMAGE.getCode(), SecurityScene.PROFILE.getCode(), user.getWxOpenid());

        auditEntity.setTraceId(traceId);
        boolean saveUserAvatarAudit = userAvatarAuditDao.saveOrUpdate(auditEntity);
        AssertUtil.isTrue(saveUserAvatarAudit, "保存用户头像审核记录失败");
        // 保存微信异步检测
        WechatAsyncCheckEntity wechatAsyncCheckEntity = WechatAsyncCheckEntity.builder()
                .traceId(traceId)
                .bizType(WechatCheckEnum.AVATAR.getCode())
                .bizId(auditEntity.getId())
                .status(WechatCheckStatusEnum.PROCESSING.getCode())
                .build();
        boolean saveWechatAsyncCheck = wechatAsyncCheckDao.save(wechatAsyncCheckEntity);
        AssertUtil.isTrue(saveWechatAsyncCheck, "保存微信异步检测记录失败");
        return true;
    }
}
