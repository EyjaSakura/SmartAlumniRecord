package com.szu.alumni.framework.excel.exception;

/**
 * Excel读取异常
 * 统一处理Excel解析过程中的各种异常情况
 */
public class ExcelReadException extends RuntimeException {

    public ExcelReadException(String message) {
        super(message);
    }

    public ExcelReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
