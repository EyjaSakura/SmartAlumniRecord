package com.szu.alumni.framework.oss.util;

import cn.hutool.core.util.StrUtil;
import org.springframework.web.multipart.MultipartFile;
import java.text.DecimalFormat;

/**
 * 文件上传工具类
 */
public class UploadUtil {

    private static String image = "gif,jpg,jpeg,png,bmp";

    private static String media = "swf,flv,mp4,wav,wma,wmv,mid,avi,mpg,asf,rm,rmvb";

    private static String audio = "mp3";

    private static String file = "doc,docx,xls,xlsx,ppt,pptx,pdf";//htm,html,txt,zip,rar,gz,bz2

    /**
     * 获取文件类型
     *
     * @param fileFormat
     */
    public static String getType(String fileFormat) {
        if(StrUtil.contains(image, fileFormat)){
            return "image";
        }else if(StrUtil.contains(media, fileFormat)){
            return "media";
        }else if(StrUtil.contains(audio, fileFormat)){
            return "audio";
        }else if(StrUtil.contains(file, fileFormat)){
            return "file";
        }else {
            return "other";
        }
    }

    /**
     * 从文件URL中提取文件路径
     * @param fileUrl 文件URL
     * @return 文件路径
     */
    public static String getFilePathFromUrl(String fileUrl) {
        // 从URL中提取路径部分
        // 例如：https://bucket-name.cos.region.myqcloud.com/path/to/file.ext
        int index = fileUrl.indexOf("/", 8); // 跳过协议部分
        if (index != -1) {
            return fileUrl.substring(index + 1);
        }
        return "";
    }

    /**
     * 从文件名获取文件类型
     * @param fileName 文件名
     * @return 文件类型
     */
    public static String getFileType(String fileName) {
        if (StrUtil.isBlank(fileName)) {
            return "unknown";
        }
        int index = fileName.lastIndexOf(".");
        if (index != -1 && index < fileName.length() - 1) {
            return fileName.substring(index + 1).toLowerCase();
        }
        return "unknown";
    }

    /**
     * 从URL中提取存储桶名称
     * @param fileUrl 文件URL
     * @return 存储桶名称
     */
    public static String getBucketNameFromUrl(String fileUrl) {
        // 从URL中提取bucket名称
        // 例如：https://bucket-name.cos.region.myqcloud.com/path/to/file.ext
        String host = fileUrl.substring(8, fileUrl.indexOf("/", 8));
        return host.split("\\.")[0];
    }

    /**
     * 计算文件大小
     *
     * @param file MultipartFile 文件
     * @return 文件大小（字节）
     */
    public static long getFileSize(MultipartFile file) {
        return file.getSize();
    }

    /**
     * 计算文件大小（可读格式）
     *
     * @param file MultipartFile 文件
     * @return 文件大小（可读格式，如：1.2MB）
     */
    public static String getReadableFileSize(MultipartFile file) {
        return getReadableFileSize(file.getSize());
    }

    /**
     * 将字节大小转换为可读格式
     *
     * @param size 字节大小
     * @return 可读格式的文件大小
     */
    public static String getReadableFileSize(long size) {
        if (size <= 0) return "0";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }
}
