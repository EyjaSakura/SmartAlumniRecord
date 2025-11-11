package com.szu.alumni.application.community.controller;

import com.szu.alumni.application.community.service.SchoolService;
import com.szu.alumni.component.common.dto.community.request.CollegePagesRequest;
import com.szu.alumni.component.common.entity.college.CollegeEntity;
import com.szu.alumni.component.common.vo.PageResult;
import com.szu.alumni.framework.base.response.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 学校相关信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/community/school")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;
    @PostMapping("/college/pages")
    public Result<PageResult<CollegeEntity>> getCollegePages(@RequestBody CollegePagesRequest request) {
        return Result.success(schoolService.getCollegePages(request));
    }

    @GetMapping("/college/test")
    public Result<String> test() {
        return Result.success("测试成功");
    }

    @PostMapping("/college")
    public Result<Boolean> addCollege(@RequestBody CollegeEntity college) {
        return Result.success(schoolService.addCollege(college));
    }
}
