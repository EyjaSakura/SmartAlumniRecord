package com.szu.alumni.component.repository.dao.alumni;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 19:29
 */
public interface AlumniDao extends IService<AlumniEntity> {
    AlumniEntity selectOneByNumber(String number);
}
