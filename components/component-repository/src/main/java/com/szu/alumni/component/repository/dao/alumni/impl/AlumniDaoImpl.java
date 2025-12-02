package com.szu.alumni.component.repository.dao.alumni.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;
import com.szu.alumni.component.repository.dao.alumni.AlumniDao;
import com.szu.alumni.component.repository.mapper.AlumniMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 19:29
 */
@Service
public class AlumniDaoImpl extends ServiceImpl<AlumniMapper, AlumniEntity> implements AlumniDao {
    @Override
    public AlumniEntity selectOneByNumber(String number) {
        return lambdaQuery()
                .select(AlumniEntity::getId)
                .eq(AlumniEntity::getNumber, number)
                .one();
    }
}
