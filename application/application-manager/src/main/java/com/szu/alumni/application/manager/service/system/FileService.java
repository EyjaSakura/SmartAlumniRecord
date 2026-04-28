package com.szu.alumni.application.manager.service.system;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/21 16:36
 */
public interface FileService {
    /**
     * 上传文件
     * @param file  文件
     * @return 文件路径
     */
    String uploadFile(MultipartFile file, String fileKey);

    /**
     * 下载文件
     * @param fileKey 文件路径
     * @param response HTTP响应对象
     */
    void downloadFile(String fileKey, HttpServletResponse response);

    /**
     * 根据文件路径下载文件
     * @param filePath 文件在COS中的路径
     * @param response HTTP响应对象
     */
    void downloadFileByPath(String filePath, HttpServletResponse response) ;

    /**
     * 删除文件
     * @param cosKey 文件在COS中的路径
     */
    void deleteFile(String cosKey);
}
