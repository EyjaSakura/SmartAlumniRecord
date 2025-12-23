package com.szu.alumni.component.common.entity.file;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/21 16:44
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("tb_file")
@Accessors(chain = true)
@Schema(description = "文件信息实体")
public class FileEntity extends BaseEntity {

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "文件key")
    private String fileKey;

    @Schema(description = "存储路径（COS key）")
    private String filePath;

    @Schema(description = "文件大小（可读格式）")
    private String fileSize;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "COS存储桶名称")
    private String bucketName;

    @Schema(description = "COS访问URL")
    private String cosUrl;

    @Schema(description = "上传人")
    private String uploadUser;
}
