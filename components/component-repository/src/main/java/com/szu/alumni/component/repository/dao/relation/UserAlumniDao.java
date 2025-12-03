package com.szu.alumni.component.repository.dao.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import jakarta.validation.constraints.NotNull;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:02
 */
public interface UserAlumniDao extends IService<UserAlumniEntity> {
    UserAlumniEntity getByUserIdAndAlumniId(@NotNull Long userId, @NotNull Long alumniId);
}
