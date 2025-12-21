package com.szu.alumni.framework.oss.service;

import cn.hutool.core.util.IdUtil;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.model.GetObjectRequest;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.szu.alumni.framework.oss.properties.CosProperties;
import com.szu.alumni.framework.oss.util.UploadUtil;
import lombok.RequiredArgsConstructor;
import org.joda.time.LocalDateTime;
import org.slf4j.Logger;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

/**
 * 腾讯云Cos对象存储服务
 * 提供文件上传到腾讯云Cos的功能
 */
@RequiredArgsConstructor
public class CosService {
    private static final Logger log = org.slf4j.LoggerFactory.getLogger(CosService.class);
    private final COSClient cosClient;
    private final CosProperties cosProperties;

    /**
     * 上传文件（MultipartFile）
     *
     * @param file MultipartFile 文件
     * @return 文件访问 URL
     */
    public String uploadFile(MultipartFile file) {
        String key = null;
        try {
            // 将 MultipartFile 转换为 File
            File tempFile = convertMultipartFileToFile(file);

            String oFileName = file.getOriginalFilename();
            // 获取文件的后缀名
            String fileFormat = oFileName.substring(oFileName.lastIndexOf(".") + 1);
            // 获取文件类型
            String type = UploadUtil.getType(fileFormat);
            // 创建对应key
            key = type + "/" + IdUtil.fastSimpleUUID() + "." + fileFormat;
            // 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    cosProperties.getBucketName(),
                    key,
                    tempFile
            );

            // 上传文件
            cosClient.putObject(putObjectRequest);

            // 删除临时文件
            tempFile.delete();

            // 生成访问 URL
            String fileUrl = generateFileUrl(key);
            log.info("文件上传成功, key: {}, url: {}", key, fileUrl);
            return fileUrl;

        } catch (Exception e) {
            log.error("文件上传失败, key: {}", key, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 上传文件（InputStream）
     *
     * @param inputStream 文件输入流
     * @param key         文件在 COS 中的路径
     * @return 文件访问 URL
     */
    public String uploadFile(InputStream inputStream, String key) {
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    cosProperties.getBucketName(),
                    key,
                    inputStream,
                    metadata
            );

            cosClient.putObject(putObjectRequest);

            String fileUrl = generateFileUrl(key);
            log.info("文件上传成功, key: {}, url: {}", key, fileUrl);
            return fileUrl;

        } catch (Exception e) {
            log.error("文件上传失败, key: {}", key, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    /**
     * 获取文件输入流
     *
     * @param key 文件在 COS 中的路径
     * @return 文件输入流
     */
    public InputStream getObjectStream(String key) {
        try {
            GetObjectRequest getObjectRequest = new GetObjectRequest(
                    cosProperties.getBucketName(),
                    key
            );
            return cosClient.getObject(getObjectRequest).getObjectContent();
        } catch (Exception e) {
            log.error("获取文件流失败, key: {}", key, e);
            throw new RuntimeException("获取文件流失败", e);
        }
    }

    /**
     * 下载文件
     *
     * @param key           文件在 COS 中的路径
     * @param localFilePath 下载到本地的路径
     */
    public void downloadFile(String key, String localFilePath) {
        try {
            GetObjectRequest getObjectRequest = new GetObjectRequest(
                    cosProperties.getBucketName(),
                    key
            );

            cosClient.getObject(getObjectRequest, new File(localFilePath));
            log.info("文件下载成功, key: {}, localPath: {}", key, localFilePath);

        } catch (Exception e) {
            log.error("文件下载失败, key: {}", key, e);
            throw new RuntimeException("文件下载失败", e);
        }
    }

    /**
     * 删除文件
     *
     * @param key 文件在 COS 中的路径
     */
    public void deleteFile(String key) {
        try {
            cosClient.deleteObject(cosProperties.getBucketName(), key);
            log.info("文件删除成功, key: {}", key);
        } catch (Exception e) {
            log.error("文件删除失败, key: {}", key, e);
            throw new RuntimeException("文件删除失败", e);
        }
    }

    /**
     * 判断文件是否存在
     *
     * @param key 文件在 COS 中的路径
     * @return 是否存在
     */
    public boolean doesFileExist(String key) {
        try {
            cosClient.getObjectMetadata(cosProperties.getBucketName(), key);
            return true;
        } catch (CosClientException e) {
            return false;
        }
    }

    /**
     * 获取文件访问 URL（公开访问）
     *
     * @param key 文件在 COS 中的路径
     * @return 文件 URL
     */
    public String generateFileUrl(String key) {

        // 使用默认域名
        return String.format("https://%s.cos.%s.myqcloud.com/%s",
                cosProperties.getBucketName(),
                cosProperties.getRegion(),
                key);

    }

    /**
     * 将 MultipartFile 转换为 File
     */
    private File convertMultipartFileToFile(MultipartFile file) throws IOException {
        File tempFile = File.createTempFile("cos-upload-", file.getOriginalFilename());
        try (InputStream inputStream = file.getInputStream();
             OutputStream outputStream = new FileOutputStream(tempFile)) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
        return tempFile;
    }
}
