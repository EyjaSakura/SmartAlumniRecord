package com.szu.alumni.component.feign.client.manager;

import com.szu.alumni.component.common.entity.dict.DictItemEntity;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 11:07
 */
@FeignClient(
        name = "alumni-manager",
        path = "/manager/dict",
        contextId = "dictClient"
)
public interface DictClient {

    /**
     * 通过字典类型查找字典项
     * @param dictType 类型
     * @return 同类型字典
     */
    @GetMapping("/type/{dictType}")
    Result<List<DictItemEntity>> getDictByDictType(@PathVariable String dictType);

}
