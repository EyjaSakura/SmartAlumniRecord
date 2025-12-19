package com.szu.alumni.application.manager.service.team;

import com.szu.alumni.component.common.dto.user.request.BindUserAlumniRequest;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:07
 */
public interface UserAlumniService {
    Boolean bindAlumni(BindUserAlumniRequest request);

    /**
     * 查询 校友档案绑定用户
     * @param alumniId 校友ID
     * @return
     */
    List<UserAlumniEntity> getUserAlumni(Long alumniId);
}
