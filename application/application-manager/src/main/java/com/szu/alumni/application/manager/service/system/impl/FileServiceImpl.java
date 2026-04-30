package com.szu.alumni.application.manager.service.system.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.szu.alumni.application.manager.service.system.FileService;
import com.szu.alumni.component.common.entity.file.FileEntity;
import com.szu.alumni.component.repository.dao.file.FileDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.oss.service.CosService;
import com.szu.alumni.framework.oss.util.UploadUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/21 16:36
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {


    private final CosService cosService;
    private final FileDao fileDao;
    /**
     * 上传文件
     *
     * @param file    文件
     * @param fileKey 文件Key
     * @return 文件路径
     */
    @Override
    public String uploadFile(MultipartFile file, String fileKey) {
        // 上传文件到COS
        String fileUrl = cosService.uploadFile(file);

        // 处理 fileKey：为空时生成唯一标识符
        String finalFileKey = StrUtil.isNotBlank(fileKey)
                ? fileKey
                : IdUtil.randomUUID();

        // 只有当 fileKey 不为空时才查询数据库（避免不必要的查询）
        if (fileKey != null && !fileKey.isEmpty()) {
            FileEntity existFileEntity = fileDao.getByFileKey(finalFileKey);
            if (existFileEntity != null) {
                existFileEntity.setFileName(file.getOriginalFilename())
                        .setFileKey(finalFileKey)
                        .setFilePath(UploadUtil.getFilePathFromUrl(fileUrl))
                        .setFileSize(UploadUtil.getReadableFileSize(file))
                        .setFileType(UploadUtil.getFileType(file.getOriginalFilename()))
                        .setBucketName(UploadUtil.getBucketNameFromUrl(fileUrl))
                        .setCosUrl(fileUrl)
                        .setUploadUser(UserContextHolder.getUsername());
                fileDao.updateById(existFileEntity);
                return fileUrl;
            }
        }

        // 构建文件信息实体
        FileEntity fileEntity = FileEntity.builder()
                .fileName(file.getOriginalFilename())
                .fileKey(finalFileKey)
                .filePath(UploadUtil.getFilePathFromUrl(fileUrl))
                .fileSize(UploadUtil.getReadableFileSize(file))
                .fileType(UploadUtil.getFileType(file.getOriginalFilename()))
                .bucketName(UploadUtil.getBucketNameFromUrl(fileUrl))
                .cosUrl(fileUrl)
                .uploadUser(UserContextHolder.getUsername())
                .build();

        // 保存文件信息到数据库
        fileDao.save(fileEntity);

        log.info("文件上传成功，文件ID: {}", fileEntity.getId());
        return fileUrl;
    }

    @Override
    public void downloadFile(String fileKey, HttpServletResponse response) {
        // 查询文件信息
        FileEntity fileEntity = fileDao.getByFileKey(fileKey);
        if (fileEntity == null) {
            throw new RuntimeException("文件不存在");
        }
        // 设置响应头
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition",
                "attachment; filename=" + URLEncoder.encode(fileEntity.getFileName(), StandardCharsets.UTF_8));
        downloadFileByPath(fileEntity.getFilePath(), response);
    }

    /**
     * 根据文件路径下载文件
     *
     * @param filePath 文件在COS中的路径
     * @param response HTTP响应对象
     */
    @Override
    public void downloadFileByPath(String filePath, HttpServletResponse response) {
        // 从COS获取文件流并写入响应
        try (InputStream inputStream = cosService.getObjectStream(filePath);
             OutputStream outputStream = response.getOutputStream()) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
        } catch (Exception e) {
            log.error("文件下载失败: {}", filePath, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    /**
     * 删除文件
     *
     * @param cosKey 文件在COS中的路径
     * @return 删除结果
     */
    @Override
    public void deleteFile(String cosKey) {
        log.info("开始删除文件: {}", cosKey);
        cosService.deleteFile(cosKey);
    }
}
