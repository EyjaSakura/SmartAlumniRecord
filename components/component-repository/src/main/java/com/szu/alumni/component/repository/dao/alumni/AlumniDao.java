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
    /**
     * 根据学号/工号 查询校友信息
     * @param number 学号
     * @return 学友信息
     */
    AlumniEntity selectOneByNumber(String number);

    /**
     * 获取校友分页
     * @param request 分页请求
     * @return 分页结果
     */
    Page<AlumniEntity> getAlumniPage(AlumniPageRequest request);

    /**
     * 根据姓名准确查询校友信息
     * @param name 姓名
     * @return 学友信息
     */
    List<AlumniEntity> getAlumniByName(String name);

    /**
     * 根据ID列表查询校友信息
     * @param ids ID列表
     * @return 学友信息
     */
    List<AlumniEntity> getAlumniListByIds(List<Long> ids);
}
