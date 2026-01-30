package com.szu.alumni.application.manager.service.team.impl;

import com.szu.alumni.application.manager.service.team.UserAlumniService;
import com.szu.alumni.component.common.constant.AlumniStatus;
import com.szu.alumni.component.common.dto.user.request.BindUserAlumniRequest;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.alumni.AlumniDao;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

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
    private final UserDao userDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean bindAlumni(BindUserAlumniRequest request) {
        log.debug("绑定校友信息：{}", request);
        AlumniEntity alumni = alumniDao.getById(request.getAlumniId());
        AssertUtil.notNull(alumni, "校友信息不存在");

        UserEntity user = userDao.getById(request.getUserId());
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);

        UserAlumniEntity byUserIdAndAlumniId = userAlumniDao.getByUserIdAndAlumniId(request.getUserId(), request.getAlumniId());
        AssertUtil.isNull(byUserIdAndAlumniId, "用户校友关系已绑定");
        // 进行绑定
        // 1. 更新校友信息
        alumni.setStatus(AlumniStatus.VERIFIED.getCode());
        boolean saveAlumni = alumniDao.updateById(alumni);
        AssertUtil.isTrue(saveAlumni, "更新校友信息失败");
        // 2. 保存用户校友关系
        boolean saveUserAlumni = userAlumniDao.save(UserAlumniEntity.builder()
                .userId(request.getUserId())
                .alumniId(request.getAlumniId())
                .build());
        AssertUtil.isTrue(saveUserAlumni, "绑定校友信息失败");
        // 3. 将本次绑定的学院信息添加到用户所属学院列表
        Long currentCollegeId = alumni.getCollegeId(); // 从校友信息获取学院ID
        List<Long> existingCollegeIds = user.getCollegeIds();

        // 初始化学院ID列表（如果为空）
        if (existingCollegeIds == null) {
            existingCollegeIds = new ArrayList<>();
        }

        // 检查并添加新的学院ID（避免重复）
        if (currentCollegeId != null && !existingCollegeIds.contains(currentCollegeId)) {
            existingCollegeIds.add(currentCollegeId);

            // 更新用户学院信息
            user.setCollegeIds(existingCollegeIds);
            boolean updateUserResult = userDao.updateById(user);
            AssertUtil.isTrue(updateUserResult, "更新用户学院信息失败");
        }
        return true;
    }

    /**
     * 查询 用户-校友关系
     * @param alumniId 校友ID
     * @return
     */
    @Override
    public List<UserAlumniEntity> getUserAlumni(Long alumniId) {
        return userAlumniDao.getByAlumniId(alumniId);
    }
}
