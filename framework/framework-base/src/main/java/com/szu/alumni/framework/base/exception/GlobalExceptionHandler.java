package com.szu.alumni.framework.base.exception;

import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.response.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理系统中的各种异常，返回统一的错误响应
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理基础异常
     *
     * @param e       异常对象
     * @param request 请求对象
     * @return 响应结果
     */
    @ExceptionHandler(BaseException.class)
    public Result<Void> handleBaseException(BaseException e, HttpServletRequest request) {
        // 记录异常日志
        log.error("请求地址：{}，发生业务异常：{}", request.getRequestURI(), e.getMessage(), e);
        // 返回统一错误响应
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理业务异常
     *
     * @param e       异常对象
     * @param request 请求对象
     * @return 响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        // 记录异常日志
        log.error("请求地址：{}，发生业务异常：{}", request.getRequestURI(), e.getMessage());
        // 返回统一错误响应
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@RequestBody参数）
     *
     * @param e       异常对象
     * @param request 请求对象
     * @return 响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        // 获取第一个校验失败的字段错误信息
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
        // 记录异常日志
        log.error("请求地址：{}，参数校验失败：{}", request.getRequestURI(), message);
        // 返回统一错误响应
        return Result.fail(ResultCode.VALIDATION_FAILED.getCode(), message);
    }

    /**
     * 处理参数绑定异常（表单参数）
     *
     * @param e       异常对象
     * @param request 请求对象
     * @return 响应结果
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        // 获取第一个校验失败的字段错误信息
        FieldError fieldError = e.getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
        // 记录异常日志
        log.error("请求地址：{}，参数绑定失败：{}", request.getRequestURI(), message);
        // 返回统一错误响应
        return Result.fail(ResultCode.VALIDATION_FAILED.getCode(), message);
    }

    /**
     * 处理约束违反异常（@PathVariable、@RequestParam参数）
     *
     * @param e       异常对象
     * @param request 请求对象
     * @return 响应结果
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        // 拼接所有违反约束的错误信息
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        // 记录异常日志
        log.error("请求地址：{}，参数校验失败：{}", request.getRequestURI(), message);
        // 返回统一错误响应
        return Result.fail(ResultCode.VALIDATION_FAILED.getCode(), message);
    }

    /**
     * 处理请求方法不支持异常
     *
     * @param e       异常对象
     * @param request 请求对象
     * @return 响应结果
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<Void> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        // 记录异常日志
        log.error("请求地址：{}，请求方法不支持：{}", request.getRequestURI(), e.getMessage());
        // 返回统一错误响应
        return Result.fail(ResultCode.METHOD_NOT_ALLOWED);
    }

    /**
     * 处理其他未知异常
     *
     * @param e       异常对象
     * @param request 请求对象
     * @return 响应结果
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        // 记录异常日志（包含堆栈信息）
        log.error("请求地址：{}，发生系统异常：", request.getRequestURI(), e);
        // 返回统一错误响应
        return Result.fail(ResultCode.INTERNAL_SERVER_ERROR);
    }
}

