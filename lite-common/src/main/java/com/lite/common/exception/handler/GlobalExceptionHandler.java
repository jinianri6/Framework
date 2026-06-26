package com.lite.common.exception.handler;

import com.lite.common.core.domain.R;
import com.lite.common.enums.ResultCode;
import com.lite.common.exception.ServiceException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常 */
    @ExceptionHandler(ServiceException.class)
    public R<Void> handleServiceException(ServiceException e) {
        log.warn("业务异常：code={}, msg={}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /** 权限不足（@PreAuthorize 抛出） */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public R<Void> handleAuthorizationDenied(AuthorizationDeniedException e) {
        log.warn("权限不足：{}", e.getMessage());
        return R.fail(ResultCode.FORBIDDEN);
    }

    /** 参数校验失败（@Validated / @Valid 触发） */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse(ResultCode.BAD_REQUEST.msg());
        log.warn("参数校验失败：{}", message);
        return R.fail(message);
    }

    /** 参数绑定失败（如类型转换错误） */
    @ExceptionHandler(BindException.class)
    public R<Void> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("参数绑定失败");
        log.warn("参数绑定失败：{}", message);
        return R.fail(message);
    }

    /** 运行时异常 */
    @ExceptionHandler(RuntimeException.class)
    public R<Void> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常：{}", request.getRequestURI(), e);
        return R.fail(ResultCode.ERROR);
    }

    /** 兜底异常 */
    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("未捕获异常：{}", request.getRequestURI(), e);
        return R.fail(ResultCode.ERROR);
    }
}
