package com.szu.alumni.component.common.dto.community.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/17 18:54
 */
@Data
public class CollegeDictResponse {

    @Schema(description = "学院字典 id - 名称")
    public HashMap<Long, String> collegeDict;
}
