package com.szu.alumni.application.manager.service.team;

import com.szu.alumni.component.common.dto.user.request.AlumniExcelRequest;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 18:52
 */
public interface AlumniService {
    List<String> batchAddAlumni(List<AlumniExcelRequest> alumniList);
}
