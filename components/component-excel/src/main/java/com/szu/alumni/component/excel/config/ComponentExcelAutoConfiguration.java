package com.szu.alumni.component.excel.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 11:00
 */

@Slf4j
@AutoConfiguration
@ComponentScan(basePackages = "com.szu.alumni.component.excel")
public class ComponentExcelAutoConfiguration{
}
