package com.szu.alumni.framework.excel.vo;

import lombok.Builder;
import lombok.Data;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 9:59
 */
@Data
@Builder
public class DictItem {
    public String label;
    public String value;
}
