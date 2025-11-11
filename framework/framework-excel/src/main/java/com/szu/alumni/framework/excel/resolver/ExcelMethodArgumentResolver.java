package com.szu.alumni.framework.excel.resolver;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.enums.ReadDefaultReturnEnum;
import com.alibaba.excel.read.builder.ExcelReaderSheetBuilder;
import com.szu.alumni.framework.excel.annotation.RequestExcel;
import com.szu.alumni.framework.excel.exception.ExcelReadException;
import com.szu.alumni.framework.excel.listener.RequestExcelReadListener;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.core.ResolvableType;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartRequest;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Excel方法参数解析器
 * 处理@RequestExcel注解，将上传的Excel文件自动转换为List<ExcelModel>
 * 核心组件，实现声明式Excel数据绑定
 */
@Slf4j
public class ExcelMethodArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(RequestExcel.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter,
                                  @Nullable ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest,
                                  @Nullable WebDataBinderFactory binderFactory) throws Exception {

        RequestExcel requestExcel = parameter.getParameterAnnotation(RequestExcel.class);
        if (requestExcel == null) {
            return Collections.emptyList();
        }

        // 获取HTTP请求
        HttpServletRequest servletRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        if (servletRequest == null) {
            throw new ExcelReadException("非HTTP请求，无法读取Excel文件");
        }

        // 检查是否为Multipart请求
        if (!(servletRequest instanceof MultipartRequest)) {
            if (requestExcel.required()) {
                throw new ExcelReadException("请求必须是multipart/form-data类型");
            }
            log.warn("请求不是Multipart类型，返回空列表");
            return Collections.emptyList();
        }

        // 获取上传的文件
        MultipartRequest multipartRequest = (MultipartRequest) servletRequest;
        MultipartFile file = multipartRequest.getFile(requestExcel.name());

        // 文件存在性校验
        if (file == null || file.isEmpty()) {
            if (requestExcel.required()) {
                throw new ExcelReadException(
                        String.format("Excel文件不能为空，请提供参数名为'%s'的文件", requestExcel.name()));
            }
            log.warn("文件参数'{}'不存在，返回空列表", requestExcel.name());
            return Collections.emptyList();
        }

        // 文件格式校验
        validateExcelFile(file);

        // 读取Excel并返回数据列表
        return readExcel(file, parameter, requestExcel);
    }

    /**
     * 读取Excel文件核心方法
     */
    private Object readExcel(MultipartFile file, MethodParameter parameter,
                             RequestExcel requestExcel) throws IOException {

        // 获取Excel模型类
        Class<?> excelModelClass = getExcelModelClass(parameter);
        if (excelModelClass == null) {
            throw new ExcelReadException(
                    "无法解析Excel数据模型类型，请确保参数类型为List<YourExcelModel>");
        }

        log.info("开始读取Excel文件: {}, Sheet: {}, 模型类: {}",
                file.getOriginalFilename(),
                StringUtils.hasText(requestExcel.sheetName()) ?
                        requestExcel.sheetName() : requestExcel.sheetIndex(),
                excelModelClass.getSimpleName());

        RequestExcelReadListener<?> listener = new RequestExcelReadListener<>();

        try {
            if (StringUtils.hasText(requestExcel.sheetName())) {
                // 通过Sheet名称读取
                EasyExcel.read(file.getInputStream(), excelModelClass, listener)
                        .sheet(requestExcel.sheetName())
                        .headRowNumber(requestExcel.headRowNumber())
                        .doRead();
            } else {
                // 通过Sheet索引读取
                EasyExcel.read(file.getInputStream(), excelModelClass, listener)
                        .sheet(requestExcel.sheetIndex())
                        .headRowNumber(requestExcel.headRowNumber())
                        .doRead();
            }

            log.info("Excel读取成功，共 {} 条数据", listener.getData().size());
            return listener.getData();

        } catch (IOException e) {
            log.error("读取Excel文件IO异常", e);
            throw new ExcelReadException("读取Excel文件失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("解析Excel数据异常", e);
            throw new ExcelReadException("Excel数据解析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取List泛型类型
     */
    @Nullable
    private Class<?> getExcelModelClass(MethodParameter parameter) {
        Class<?> paramType = parameter.getParameterType();
        if (!List.class.isAssignableFrom(paramType)) {
            throw new ExcelReadException(
                    "@RequestExcel注解必须用于List类型参数，例如：List<YourExcelModel>");
        }

        // 获取泛型类型
        ResolvableType resolvableType = ResolvableType.forMethodParameter(parameter);
        if (resolvableType.getGenerics().length == 0) {
            throw new ExcelReadException(
                    "无法解析List的泛型类型，请明确指定泛型，如：List<YourExcelModel>");
        }

        ResolvableType genericType = resolvableType.getGeneric(0);
        Class<?> modelClass = genericType.resolve();
        if (modelClass == null) {
            throw new ExcelReadException(
                    "无法解析List的泛型类型，请明确指定泛型，如：List<YourExcelModel>");
        }

        return modelClass;
    }

    /**
     * 验证Excel文件格式
     */
    private void validateExcelFile(MultipartFile file) {
        String contentType = file.getContentType();
        String originalFilename = file.getOriginalFilename();

        boolean isValid = isValidExcelFile(contentType, originalFilename);
        if (!isValid) {
            throw new ExcelReadException(
                    String.format("文件'%s'格式错误，请上传Excel文件(.xlsx或.xls)",
                            originalFilename));
        }
    }

    /**
     * 判断文件是否为Excel格式
     */
    private boolean isValidExcelFile(String contentType, String filename) {
        if (StringUtils.hasText(contentType)) {
            return contentType.contains("spreadsheet") ||
                    contentType.contains("excel") ||
                    contentType.contains("vnd.ms-excel") ||
                    contentType.contains("vnd.openxmlformats-officedocument");
        }

        if (StringUtils.hasText(filename)) {
            String lowerName = filename.toLowerCase();
            return lowerName.endsWith(".xlsx") || lowerName.endsWith(".xls");
        }

        return false;
    }
}
