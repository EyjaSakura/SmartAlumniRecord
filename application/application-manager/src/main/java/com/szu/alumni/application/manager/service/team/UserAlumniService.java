package com.szu.alumni.application.manager.service.team;

import com.szu.alumni.component.common.dto.user.request.BindUserAlumniRequest;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:07
 */
public interface UserAlumniService {
    Boolean bindAlumni(BindUserAlumniRequest request);
}
