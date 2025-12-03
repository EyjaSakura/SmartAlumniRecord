package com.szu.alumni.component.repository.dao.relation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.mapper.UserAlumniMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:02
 */
@Service
public class UserAlumniDaoImpl extends ServiceImpl<UserAlumniMapper, UserAlumniEntity> implements UserAlumniDao {
    @Override
    public UserAlumniEntity getByUserIdAndAlumniId(Long userId, Long alumniId) {
        return lambdaQuery()
                .eq(UserAlumniEntity::getUserId, userId)
                .eq(UserAlumniEntity::getAlumniId, alumniId)
                .one();
    }
}
