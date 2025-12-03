package com.szu.alumni.application.auth.service.impl;

import com.szu.alumni.application.auth.service.UserAlumniService;
import com.szu.alumni.component.common.dto.user.request.BindUserAlumniRequest;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:07
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAlumniServiceImpl implements UserAlumniService {

    private final UserAlumniDao userAlumniDao;

    @Override
    public Boolean bindAlumni(BindUserAlumniRequest request) {
        log.debug("绑定校友信息：{}", request);
        UserAlumniEntity byUserIdAndAlumniId = userAlumniDao.getByUserIdAndAlumniId(request.getUserId(), request.getAlumniId());
        AssertUtil.isNull(byUserIdAndAlumniId, "用户校友关系已绑定");
        userAlumniDao.save(UserAlumniEntity.builder()
                .userId(request.getUserId())
                .alumniId(request.getAlumniId())
                .build());
        return userAlumniDao.save(UserAlumniEntity.builder()
                .userId(request.getUserId())
                .alumniId(request.getAlumniId())
                .build());
    }
}
