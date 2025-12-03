package com.szu.alumni.component.repository.dao.alumni;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.alumni.request.AlumniPageRequest;
import com.szu.alumni.component.common.entity.alumni.AlumniEntity;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 19:29
 */
public interface AlumniDao extends IService<AlumniEntity> {
    AlumniEntity selectOneByNumber(String number);

    Page<AlumniEntity> getAlumniPage(AlumniPageRequest request);

    List<AlumniEntity> getAlumniByName(String name);
}
