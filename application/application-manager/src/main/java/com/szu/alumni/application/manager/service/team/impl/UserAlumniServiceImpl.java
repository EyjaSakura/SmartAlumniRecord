package com.szu.alumni.application.manager.service.team.impl;

import com.szu.alumni.application.manager.service.team.UserAlumniService;
import com.szu.alumni.component.common.constant.AlumniStatus;
import com.szu.alumni.component.common.dto.user.request.BindUserAlumniRequest;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import com.szu.alumni.component.repository.dao.alumni.AlumniDao;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final AlumniDao alumniDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean bindAlumni(BindUserAlumniRequest request) {
        log.debug("绑定校友信息：{}", request);
        AlumniEntity alumni = alumniDao.getById(request.getAlumniId());
        AssertUtil.notNull(alumni, "校友信息不存在");

        UserAlumniEntity byUserIdAndAlumniId = userAlumniDao.getByUserIdAndAlumniId(request.getUserId(), request.getAlumniId());
        AssertUtil.isNull(byUserIdAndAlumniId, "用户校友关系已绑定");

        boolean saveUserAlumni = userAlumniDao.save(UserAlumniEntity.builder()
                .userId(request.getUserId())
                .alumniId(request.getAlumniId())
                .build());
        AssertUtil.isTrue(saveUserAlumni, "绑定校友信息失败");
        alumni.setStatus(AlumniStatus.VERIFIED.getCode());
        return alumniDao.updateById(alumni);
    }
}
