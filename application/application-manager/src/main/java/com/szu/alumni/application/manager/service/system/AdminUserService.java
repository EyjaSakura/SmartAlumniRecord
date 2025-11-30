package com.szu.alumni.application.manager.service.system;

import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.user.request.AdminUserPagesRequest;
import com.szu.alumni.component.common.dto.user.request.AdminUserUpdateRequest;
import com.szu.alumni.component.common.dto.user.request.CreateCollegeAdminRequest;
import com.szu.alumni.component.common.dto.user.response.AdminUserDetailsResponse;
import com.szu.alumni.component.common.dto.user.response.AdminUserPageResponse;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/11/28 13:16
 */
public interface AdminUserService {
    PageResult<AdminUserPageResponse> getAdminUserPages(AdminUserPagesRequest request);

    Boolean resetPassword(Long userId);

    AdminUserDetailsResponse getAdminUserDetails(Long userId);

    Boolean updateAdminUser(AdminUserUpdateRequest request);

    Boolean createCollegeAdmin(CreateCollegeAdminRequest request);
}
