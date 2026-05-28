package com.szu.alumni.application.manager.util;

import com.szu.alumni.framework.base.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.Set;

/**
 * 文件上传校验工具类
 * 提供文件类型、大小、内容等安全检查
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
public class FileUploadValidator {

    /**
     * 允许的文件扩展名白名单
     */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            // 图片
            "jpg", "jpeg", "png", "gif", "bmp", "webp",
            // 文档
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt",
            // 压缩文件
            "zip", "rar", "7z"
    );

    /**
     * 允许的 Content-Type 白名单
     */
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            // 图片
            "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp",
            // 文档
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "text/plain",
            // 压缩文件
            "application/zip", "application/x-rar-compressed", "application/x-7z-compressed"
    );

    /**
     * 文件扩展名与 Content-Type 映射关系
     */
    private static final Map<String, Set<String>> EXTENSION_CONTENT_TYPE_MAP;
    
    static {
        Map<String, Set<String>> map = new java.util.HashMap<>();
        map.put("jpg", Set.of("image/jpeg"));
        map.put("jpeg", Set.of("image/jpeg"));
        map.put("png", Set.of("image/png"));
        map.put("gif", Set.of("image/gif"));
        map.put("bmp", Set.of("image/bmp"));
        map.put("webp", Set.of("image/webp"));
        map.put("pdf", Set.of("application/pdf"));
        map.put("doc", Set.of("application/msword"));
        map.put("docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
        map.put("xls", Set.of("application/vnd.ms-excel"));
        map.put("xlsx", Set.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        map.put("ppt", Set.of("application/vnd.ms-powerpoint"));
        map.put("pptx", Set.of("application/vnd.openxmlformats-officedocument.presentationml.presentation"));
        map.put("txt", Set.of("text/plain"));
        map.put("zip", Set.of("application/zip"));
        map.put("rar", Set.of("application/x-rar-compressed"));
        map.put("7z", Set.of("application/x-7z-compressed"));
        EXTENSION_CONTENT_TYPE_MAP = Map.copyOf(map);
    }

    /**
     * 校验文件（完整校验）
     *
     * @param file 上传的文件
     * @throws BusinessException 校验失败时抛出异常
     */
    public static void validateFile(MultipartFile file) {
        // 1. 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        // 3. 校验文件扩展名
        validateFileExtension(file);

        // 4. 校验 Content-Type
        validateFileContentType(file);

        // 5. 校验扩展名与 Content-Type 是否匹配
        validateExtensionMatchContentType(file);
    }

    /**
     * 校验文件扩展名
     *
     * @param file 上传的文件
     * @throws BusinessException 扩展名不在白名单时抛出异常
     */
    public static void validateFileExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new BusinessException("文件名不能为空");
        }

        // 检查是否包含扩展名
        if (!originalFilename.contains(".")) {
            throw new BusinessException("文件名必须包含扩展名");
        }

        // 获取扩展名（转为小写）
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase().trim();

        // 检查扩展名是否在白名单中
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("不支持的文件类型：" + extension + "，请上传允许的文件类型");
        }
    }

    /**
     * 校验文件 Content-Type
     *
     * @param file 上传的文件
     * @throws BusinessException Content-Type 不在白名单时抛出异常
     */
    public static void validateFileContentType(MultipartFile file) {
        String contentType = file.getContentType();

        if (contentType == null || contentType.trim().isEmpty()) {
            throw new BusinessException("无法识别的文件类型");
        }

        // 检查 Content-Type 是否在白名单中
        if (!ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BusinessException("非法的文件类型：" + contentType);
        }
    }

    /**
     * 校验文件扩展名与 Content-Type 是否匹配
     * 防止 Content-Type 伪造
     *
     * @param file 上传的文件
     * @throws BusinessException 扩展名与 Content-Type 不匹配时抛出异常
     */
    public static void validateExtensionMatchContentType(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();

        if (originalFilename == null || contentType == null) {
            return;
        }

        // 获取扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase().trim();

        // 获取该扩展名允许的 Content-Type 列表
        Set<String> allowedContentTypes = EXTENSION_CONTENT_TYPE_MAP.get(extension);

        if (allowedContentTypes == null) {
            log.warn("未找到扩展名 {} 的 Content-Type 映射关系", extension);
            return;
        }

        // 检查 Content-Type 是否在允许的列表中
        if (!allowedContentTypes.contains(contentType.toLowerCase())) {
            throw new BusinessException(
                    String.format("文件扩展名 (.%s) 与实际类型 (%s) 不匹配，可能存在安全风险", 
                            extension, contentType));
        }
    }

    /**
     * 生成安全的文件名
     * 使用 UUID 避免文件名冲突和路径遍历攻击
     *
     * @param originalFilename 原始文件名
     * @return 安全的文件名
     */
    public static String generateSafeFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new BusinessException("文件名不能为空");
        }

        // 获取扩展名
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase().trim();

        // 生成 UUID 作为文件名
        return java.util.UUID.randomUUID().toString().replace("-", "") + "." + extension;
    }

    /**
     * 检查文件名是否包含路径遍历攻击
     *
     * @param filename 文件名
     * @throws BusinessException 包含路径遍历时抛出异常
     */
    public static void checkPathTraversal(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return;
        }

        // 检查是否包含路径分隔符
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new BusinessException("非法的文件名，可能存在路径遍历攻击");
        }
    }
}
