package com.szu.alumni.framework.excel.listener;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 14:27
 */
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.szu.alumni.framework.excel.annotation.ExcelLine;
import com.szu.alumni.framework.excel.handler.DictConverter;
import com.szu.alumni.framework.excel.utils.SpringBeanUtils;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel读取监听器
 * 用于收集Excel解析后的数据
 * @param <T> Excel数据模型类型
 */
@Slf4j
@Getter
public class RequestExcelReadListener<T> extends AnalysisEventListener<T> {

    /**
     * 收集的Excel数据列表
     */
    private final List<T> data = new ArrayList<>();

    /**
     * 当前行号（从1开始）
     */
    private int currentRowNumber = 1;

    private final DictConverter dictConverter;

    public RequestExcelReadListener() {
        this.dictConverter = SpringBeanUtils.getBean(DictConverter.class);
    }

    @Override
    public void invoke(T t, AnalysisContext context) {
        // 自动注入行号
        injectLineNum(t, context.readRowHolder().getRowIndex() + 1);
        // 字典转换
        if (dictConverter != null) {
            dictConverter.convertDictFields(t);
        }
        data.add(t);
        currentRowNumber = context.readRowHolder().getRowIndex() + 1;

        // 每1000条记录一次日志，避免大文件日志过多
        if (data.size() % 1000 == 0) {
            log.debug("已读取 {} 条Excel数据", data.size());
        }
    }

    /**
     * 自动注入行号到标注了@ExcelLine的字段
     */
    private void injectLineNum(T t, int lineNum) {
        Field[] fields = t.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(ExcelLine.class)) {
                try {
                    field.setAccessible(true);
                    if (field.getType().equals(Integer.class) || field.getType().equals(int.class)) {
                        field.set(t, lineNum);
                    }
                } catch (IllegalAccessException e) {
                    log.warn("无法设置行号字段: {}", field.getName(), e);
                }
            }
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("Excel文件解析完成，总计读取 {} 条数据", data.size());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        // 获取当前行号
        Integer rowIndex = context.readRowHolder() != null ?
                context.readRowHolder().getRowIndex() + 1 : currentRowNumber;

        log.error("Excel解析异常，行号: {}, 错误: {}", rowIndex, exception.getMessage(), exception);

        // 抛出运行时异常，中断读取
        throw new RuntimeException(
                String.format("Excel第%s行数据解析失败: %s", rowIndex, exception.getMessage()),
                exception);
    }
}
