package com.yunji.netty.handler;


import com.yunji.netty.domain.Result;
import com.yunji.netty.domain.exception.DemoModeException;
import com.yunji.netty.domain.exception.ServiceException;
import com.yunji.netty.util.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import static com.yunji.netty.constant.HTTPStatus.*;

/**
 * @version 1.0
 * @Project yunji-cabinet-mall
 * @Package com.yunji.handler
 * @FileName GlobalExceptionHandler.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-07-29 11:05:43
 * @Description 全局异常处理器
 * @Modification Author                    History Time			Version				Description
 * ----------------------------------------------------------------------------------
 * xiaozhang0803@163.com	2020-12-25 09:34:31		1.0					通道表
 * @since JDK 1.8.0_202
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logs = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Resource
    HttpServletRequest request;

    /**
     * 权限校验异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Result<String> handleAccessDeniedException(AccessDeniedException e) {
        logs.info("【全局异常】访问权限异常");
        String requestURI = request.getRequestURI();
        logs.error("请求地址'{}',权限校验失败'{}'", requestURI, e.getMessage());
        return Result.failure(FORBIDDEN, "没有权限，请联系管理员授权");
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<String> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        logs.info("【全局异常】访问方式异常");
        String requestURI = request.getRequestURI();
        logs.error("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());
        return Result.failure(NOT_FOUND, e.getMessage());
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public Result<String> handleServiceException(ServiceException e) {
        logs.info("【全局异常】业务处理异常");
        logs.error(e.getMessage(), e);
        Integer code = e.getCode();
        return BeanUtils.isNotNull(code) ? Result.failure(code, e.getMessage()) : Result.failure(BUSINESS, e.getMessage());
    }

    /**
     * 请求路径中缺少必需的路径变量
     */
    @ExceptionHandler(MissingPathVariableException.class)
    public Result<String> handleMissingPathVariableException(MissingPathVariableException e) {
        logs.info("【全局异常】参数处理异常");
        String requestURI = request.getRequestURI();
        logs.error("请求路径中缺少必需的路径变量'{}',发生系统异常.", requestURI, e);
        return Result.failure(BAD_REQUEST, String.format("请求路径中缺少必需的路径变量[%s]", e.getVariableName()));
    }

    /**
     * 请求参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<String> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        logs.info("【全局异常】参数类型异常");
        String requestURI = request.getRequestURI();
        logs.error("请求参数类型不匹配'{}',发生系统异常.", requestURI, e);
        return Result.failure(BAD_REQUEST, String.format("请求参数类型不匹配，参数[%s]要求类型为：'%s'，但输入值为：'%s'", e.getName(), e.getRequiredType().getName(), e.getValue()));
    }

    /**
     * 拦截未知的运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        logs.info("【全局异常】处理未知异常");
        String requestURI = request.getRequestURI();
        logs.error("请求地址'{}',发生未知异常.", requestURI, e);
        return Result.failure(BUSINESS, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<String> handleException(IllegalArgumentException e) {
        logs.info("【全局异常】业务异常");
        String requestURI = request.getRequestURI();
        logs.error("请求地址'{}',发生系统异常.", requestURI, e);
        return Result.failure(BUSINESS, e.getMessage());
    }

    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        logs.info("【全局异常】处理未知异常");
        String requestURI = request.getRequestURI();
        logs.error("请求地址'{}',发生系统异常.", requestURI, e);
        return Result.failure("系统异常,请查看日志信息");
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(BindException.class)
    public Result<String> handleBindException(BindException e) {
        logs.error(e.getMessage(), e);
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return Result.failure(message);
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        logs.error(e.getMessage(), e);
        String message = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.failure(BUSINESS, message);
    }

    /**
     * 演示模式异常
     */
    @ExceptionHandler(DemoModeException.class)
    public Result<String> handleDemoModeException(DemoModeException e) {
        return Result.failure("演示模式，不允许操作");
    }
}
