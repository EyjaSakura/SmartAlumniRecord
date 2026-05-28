package com.szu.alumni.application.manager.controller.system;

import com.szu.alumni.application.manager.service.system.FileService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/21 16:34
 */
@Slf4j
@RestController
@RequestMapping("/manager/file")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件管理相关接口")
public class FileController {

    private final FileService fileService;

    /**
     * 上传文件通用接口
     * @param file 文件
     * @param fileKey 文件 key（可选）
     * @return 文件路径
     */
    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "上传文件 普通上传不带 key 带 key 上传用于后续指定获取")
    public Result<String> uploadFile(
            @Schema(description = "上传的文件", requiredMode = Schema.RequiredMode.REQUIRED) 
            @RequestParam("file") MultipartFile file, 
            @Schema(description = "文件 key（可选）") 
            @RequestParam (required = false) String fileKey) {
        return Result.success(fileService.uploadFile(file, fileKey));
    }

    /**
     * 下载文件
     * @param fileKey 文件key
     * @param response HTTP响应对象
     */
    @GetMapping("/download/{fileKey}")
    @Operation(summary = "下载文件", description = "根据文件key下载文件")
    public Result<Void> downloadFile(
            @PathVariable String fileKey,
            HttpServletResponse response) {
        fileService.downloadFile(fileKey, response);
        return Result.success();
    }

    /**
     * 删除 cos上的文件
     * @return
     */
    @PostMapping("/delete")
    @RequirePermission("file:delete")
    public Result<Void> deleteFile(@RequestBody Map<String,String> body) {
        String cosKey = body.get("cosKey");
        fileService.deleteFile(cosKey);
        return Result.success();
    }


}
