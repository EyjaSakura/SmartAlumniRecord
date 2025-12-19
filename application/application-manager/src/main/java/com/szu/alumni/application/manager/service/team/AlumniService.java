package com.szu.alumni.application.manager.service.team;

import com.szu.alumni.component.common.dto.alumni.request.AlumniExcelRequest;
import com.szu.alumni.component.common.dto.alumni.request.AlumniPageRequest;
import com.szu.alumni.component.common.dto.alumni.request.CreateAlumniRequest;
import com.szu.alumni.component.common.dto.alumni.request.UpdateAlumniRequest;
import com.szu.alumni.component.common.dto.alumni.response.AlumniExcelResponse;
import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import com.szu.alumni.component.common.dto.page.PageResult;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 18:52
 */
public interface AlumniService {
    AlumniExcelResponse batchAddAlumni(List<AlumniExcelRequest> alumniList);

    boolean addAlumni(CreateAlumniRequest request);

    PageResult<AlumniPageResponse> getAlumniPage(AlumniPageRequest request);

    List<AlumniPageResponse> getAlumniByName(String name);

    List<AlumniPageResponse> getAlumniListByIds(List<Long> ids);

    boolean deleteAlumniById(Long id);

    boolean updateAlumniById(UpdateAlumniRequest request);
}
