package com.szu.alumni.application.manager.controller.team;

import com.szu.alumni.application.manager.service.team.AlumniService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.alumni.request.AlumniExcelRequest;
import com.szu.alumni.component.common.dto.alumni.response.AlumniExcelResponse;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.excel.annotation.RequestExcel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 校友档案信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/manager/alumni")
@RequiredArgsConstructor
@RequirePermission("alumni")
public class AlumniController {

    private final AlumniService alumniService;

    /**
     * 批量上传校友信息
     * @param alumniList 校友信息 excel导入
     * @return 错误信息
     */
    @PostMapping("/batch")
    public Result<AlumniExcelResponse> batchAddAlumni(@RequestExcel List<AlumniExcelRequest> alumniList) {
        AlumniExcelResponse alumniExcelResponse = alumniService.batchAddAlumni(alumniList);
        return Result.success(alumniExcelResponse);
    }


}
