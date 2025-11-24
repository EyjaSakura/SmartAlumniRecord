package com.szu.alumni.application.community.controller;

import com.szu.alumni.application.community.service.CommunityService;
import com.szu.alumni.application.community.service.impl.CommunityServiceImpl;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.oss.service.CosService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 社区控制器
 * 提供帖子、评论等相关接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;
    private final CosService cosService;

    /**
     * 发布帖子接口
     *
     * @param title   帖子标题
     * @param content 帖子内容
     * @return 帖子ID
     */
    @PostMapping("/post")
    public Result<Long> publishPost(@RequestParam String title,
                                     @RequestParam String content) {
        log.info("发布帖子请求：title={}", title);
        // 调用社区服务发布帖子
        Long postId = communityService.publishPost(title, content);
        // 返回成功响应
        return Result.success("发布成功", postId);
    }

    /**
     * 测试接口
     *
     * @return 测试消息
     */
    @GetMapping("/test")
    public Result<String> test() {
        return Result.success("社区服务正常运行！");
    }

    /**
     * 测试上传接口
     * @param file 上传的文件
     * @return url
     */
    @PostMapping("/upload")
    public Result<String> testUpload(MultipartFile file) {
        return Result.success(cosService.uploadFile(file));
    }
}

