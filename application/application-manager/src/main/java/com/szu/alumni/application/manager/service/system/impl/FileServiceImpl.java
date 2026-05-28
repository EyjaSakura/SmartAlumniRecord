package com.szu.alumni.application.manager.service.system.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.szu.alumni.application.manager.service.system.FileService;
import com.szu.alumni.application.manager.util.FileUploadValidator;
import com.szu.alumni.component.common.entity.file.FileEntity;
import com.szu.alumni.component.repository.dao.file.FileDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.oss.service.CosService;
import com.szu.alumni.framework.oss.util.UploadUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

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
    
    // Redis 限流相关
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 上传频率限制：每分钟最多 20 次
     */
    private static final int UPLOAD_RATE_LIMIT = 20;
    
    /**
     * 限流时间窗口：60 秒
     */
    private static final long RATE_LIMIT_WINDOW = 60;
    /**
     * 上传文件
     *
     * @param file    文件
     * @param fileKey 文件 Key
     * @return 文件路径
     */
    @Override
    public String uploadFile(MultipartFile file, String fileKey) {
        // 获取当前用户 ID（兼容旧调用方式）
        Long userId = UserContextHolder.getUserId();
        return uploadFile(file, fileKey, userId);
    }
    
    /**
     * 上传文件（带限流控制）
     *
     * @param file    文件
     * @param fileKey 文件 Key
     * @param userId  用户 ID（用于限流）
     * @return 文件路径
     */
    public String uploadFile(MultipartFile file, String fileKey, Long userId) {
        // 1. 检查上传频率限制
        checkUploadRateLimit(userId);
        
        // 2. 文件安全检查
        FileUploadValidator.validateFile(file);
        
        // 3. 检查文件名是否包含路径遍历攻击
        String originalFilename = file.getOriginalFilename();
        FileUploadValidator.checkPathTraversal(originalFilename);
        
        // 4. 生成安全的文件名（防止文件名冲突和路径遍历）
        String safeFileName = FileUploadValidator.generateSafeFileName(originalFilename);
        log.info("文件上传校验通过，原始文件名：{}, 安全文件名：{}", originalFilename, safeFileName);
        
        // 5. 上传文件到 COS（使用临时包装的文件，保留原始 Content-Type）
        String fileUrl = cosService.uploadFile(file);

        // 6. 处理 fileKey：为空时生成唯一标识符
        String finalFileKey = StrUtil.isNotBlank(fileKey)
                ? fileKey
                : IdUtil.randomUUID();

        // 7. 只有当 fileKey 不为空时才查询数据库（避免不必要的查询）
        if (fileKey != null && !fileKey.isEmpty()) {
            FileEntity existFileEntity = fileDao.getByFileKey(finalFileKey);
            if (existFileEntity != null) {
                existFileEntity.setFileName(safeFileName)
                        .setFileKey(finalFileKey)
                        .setFilePath(UploadUtil.getFilePathFromUrl(fileUrl))
                        .setFileSize(UploadUtil.getReadableFileSize(file))
                        .setFileType(UploadUtil.getFileType(safeFileName))
                        .setBucketName(UploadUtil.getBucketNameFromUrl(fileUrl))
                        .setCosUrl(fileUrl)
                        .setUploadUser(UserContextHolder.getUsername());
                fileDao.updateById(existFileEntity);
                log.info("文件更新成功，文件 ID: {}", existFileEntity.getId());
                return fileUrl;
            }
        }

        // 8. 构建文件信息实体（使用安全文件名）
        FileEntity fileEntity = FileEntity.builder()
                .fileName(safeFileName)
                .fileKey(finalFileKey)
                .filePath(UploadUtil.getFilePathFromUrl(fileUrl))
                .fileSize(UploadUtil.getReadableFileSize(file))
                .fileType(UploadUtil.getFileType(safeFileName))
                .bucketName(UploadUtil.getBucketNameFromUrl(fileUrl))
                .cosUrl(fileUrl)
                .uploadUser(UserContextHolder.getUsername())
                .build();

        // 9. 保存文件信息到数据库
        fileDao.save(fileEntity);

        log.info("文件上传成功，文件 ID: {}, 用户 ID: {}", fileEntity.getId(), userId);
        return fileUrl;
    }
    
    /**
     * 检查上传频率限制
     * 使用 Redis 实现分布式限流
     *
     * @param userId 用户 ID
     * @throws BusinessException 超过限流阈值时抛出异常
     */
    private void checkUploadRateLimit(Long userId) {
        if (userId == null) {
            return;
        }
        
        String key = "upload:limit:" + userId;
        
        try {
            // 原子操作：递增计数
            Long count = redisTemplate.opsForValue().increment(key);
            
            // 如果是第一次上传，设置过期时间
            if (count == 1) {
                redisTemplate.expire(key, RATE_LIMIT_WINDOW, TimeUnit.SECONDS);
                log.debug("用户 {} 开始新的上传限流窗口", userId);
            }
            
            // 检查是否超过限流阈值
            if (count > UPLOAD_RATE_LIMIT) {
                Long expireTime = redisTemplate.getExpire(key);
                throw new BusinessException(
                        String.format("上传频率过高，请在 %d 秒后重试（限流：%d 次/分钟）", 
                                expireTime != null ? expireTime : 60, UPLOAD_RATE_LIMIT));
            }
            
            log.debug("用户 {} 当前上传次数：{}", userId, count);
            
        } catch (BusinessException e) {
            // 业务异常直接抛出
            throw e;
        } catch (Exception e) {
            // Redis 异常时不阻止上传，仅记录日志
            log.warn("Redis 限流检查失败，跳过限流控制：{}", e.getMessage());
        }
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
