package com.szu.alumni.application.auth.service.impl;

import com.szu.alumni.application.auth.service.ProfileService;
import com.szu.alumni.component.common.dto.profile.response.ProfileResponse;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:22
 */
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserDao userDao;
    private final UserAlumniDao userAlumniDao;


    /**
     * 获取个人资料
     * 用户资料 + 校友信息
     * @return 个人资料
     */
    @Override
    public ProfileResponse getProfileByUserId(Long userId) {
        return null;
    }
}
