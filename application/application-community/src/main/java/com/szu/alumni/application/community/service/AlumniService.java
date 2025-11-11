package com.szu.alumni.application.community.service;

import com.szu.alumni.component.common.vo.AlumniExcelVO;
import com.szu.alumni.framework.base.response.Result;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 18:52
 */
public interface AlumniService {
    List<String> batchAddAlumni(List<AlumniExcelVO> alumniList);
}
