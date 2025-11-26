package com.szu.alumni.application.manager.service.team;

import com.szu.alumni.component.common.dto.college.request.CollegePagesRequest;
import com.szu.alumni.component.common.dto.college.request.CreateCollegeRequest;
import com.szu.alumni.component.common.dto.college.response.CollegeDictResponse;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.component.common.dto.page.PageResult;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 12:55
 */

public interface CollegeService {
    PageResult<CollegeEntity> getCollegePages(CollegePagesRequest request);

    Boolean addCollege(CreateCollegeRequest college);

    Boolean deleteCollege(Long id);

    Boolean updateCollege(CollegeEntity college);

    CollegeDictResponse getCollegeDict();
}
