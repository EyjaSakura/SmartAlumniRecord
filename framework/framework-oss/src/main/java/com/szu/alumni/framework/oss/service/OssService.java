package com.szu.alumni.framework.oss.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.oss.properties.OssProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.Date;

/**
 * OSS文件上传服务
 * 提供文件上传到阿里云OSS的功能
 * 通过OssAutoConfiguration自动配置注入
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RequiredArgsConstructor
public class OssService {

    private final OSS ossClient;
    private final OssProperties ossProperties;

    /**
     * 上传文件
     *
     * @param inputStream 文件输入流
     * @param fileName    原始文件名
     * @return 文件访问URL
     */
    public String uploadFile(InputStream inputStream, String fileName) {
        try {

            // 生成唯一文件名：日期路径 + UUID + 原始文件扩展名
            String datePath = DateUtil.format(new Date(), "yyyy/MM/dd/");
            String fileExtension = getFileExtension(fileName);
            String uniqueFileName = ossProperties.getPrefix() + datePath + IdUtil.simpleUUID() + fileExtension;

            // 创建上传请求
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossProperties.getBucketName(),
                    uniqueFileName,
                    inputStream
            );

            // 上传文件到OSS
            ossClient.putObject(putObjectRequest);

            // 返回文件访问URL
            String fileUrl;
            if (StrUtil.isNotBlank(ossProperties.getDomain())) {
                // 使用自定义域名
                fileUrl = ossProperties.getDomain() + "/" + uniqueFileName;
            } else {
                // 使用OSS默认域名
                fileUrl = "https://" + ossProperties.getBucketName() + "." + ossProperties.getEndpoint() + "/" + uniqueFileName;
            }

            log.info("文件上传成功，URL：{}", fileUrl);
            return fileUrl;

        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ResultCode.OSS_UPLOAD_ERROR);
        }
    }

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     */
    public void deleteFile(String fileUrl) {
        try {
            // 从URL中提取文件路径
            String objectName = extractObjectNameFromUrl(fileUrl);

            // 删除文件
            ossClient.deleteObject(ossProperties.getBucketName(), objectName);

            log.info("文件删除成功，路径：{}", objectName);

        } catch (Exception e) {
            log.error("文件删除失败", e);
            throw new BusinessException("文件删除失败");
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param fileName 文件名
     * @return 扩展名（包含点号）
     */
    private String getFileExtension(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf(".");
        return dotIndex > 0 ? fileName.substring(dotIndex) : "";
    }

    /**
     * 从URL中提取对象名称
     *
     * @param fileUrl 文件URL
     * @return 对象名称
     */
    private String extractObjectNameFromUrl(String fileUrl) {
        if (StrUtil.isBlank(fileUrl)) {
            return "";
        }
        // 如果是自定义域名
        if (StrUtil.isNotBlank(ossProperties.getDomain()) && fileUrl.startsWith(ossProperties.getDomain())) {
            return fileUrl.substring(ossProperties.getDomain().length() + 1);
        }
        // 如果是OSS默认域名
        String pattern = ossProperties.getBucketName() + "." + ossProperties.getEndpoint() + "/";
        int index = fileUrl.indexOf(pattern);
        if (index > 0) {
            return fileUrl.substring(index + pattern.length());
        }
        return fileUrl;
    }
}

