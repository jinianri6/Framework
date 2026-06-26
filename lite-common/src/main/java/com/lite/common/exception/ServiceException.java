package com.lite.common.exception;

/**
 * 业务异常 —— Service 层主动抛出，由 GlobalExceptionHandler 统一处理
 */
public class ServiceException extends BaseException {

    private static final long serialVersionUID = 1L;

    /** 默认错误码 */
    private static final int DEFAULT_CODE = 500;

    public ServiceException(String message) {
        super(DEFAULT_CODE, message);
    }

    public ServiceException(int code, String message) {
        super(code, message);
    }

    public ServiceException(String message, Throwable cause) {
        super(DEFAULT_CODE, message, cause);
    }
}
