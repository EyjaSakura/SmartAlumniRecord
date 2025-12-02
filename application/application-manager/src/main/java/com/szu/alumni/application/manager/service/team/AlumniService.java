package com.szu.alumni.application.manager.service.team;

import com.szu.alumni.component.common.dto.alumni.request.AlumniExcelRequest;
import com.szu.alumni.component.common.dto.alumni.response.AlumniExcelResponse;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 18:52
 */
public interface AlumniService {
    AlumniExcelResponse batchAddAlumni(List<AlumniExcelRequest> alumniList);
}
