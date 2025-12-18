package com.szu.alumni.framework.base.exception;

import com.szu.alumni.framework.base.response.ResultCode;

import java.io.Serial;

/**
 * 业务异常类
 * 用于业务逻辑处理中的异常情况
 * 
 * @author SmartAlumniRecord
 */
public class BusinessException extends BaseException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 构造方法
     *
     * @param message 错误消息
     */
    public BusinessException(String message) {
        super(ResultCode.BUSINESS_ERROR.getCode(), message);
    }

    /**
     * 构造方法
     *
     * @param code    错误码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(code, message);
    }

    /**
     * 构造方法
     *
     * @param resultCode 结果码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode);
    }

    /**
     * 构造方法
     *
     * @param resultCode 结果码枚举
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(resultCode.getCode(), String.format(resultCode.getMessage(), message));
    }

    /**
     * 构造方法
     *
     * @param message 错误消息
     * @param cause   原始异常
     */
    public BusinessException(String message, Throwable cause) {
        super(ResultCode.BUSINESS_ERROR.getCode(), message, cause);
    }
}

