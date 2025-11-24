package com.szu.alumni.framework.oss.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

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
}
