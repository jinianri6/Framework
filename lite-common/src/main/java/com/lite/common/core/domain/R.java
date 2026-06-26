package com.lite.common.core.domain;

import com.lite.common.enums.ResultCode;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一响应体 —— 强类型泛型类，完美支持 Knife4j/Swagger 文档生成
 *
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private int code;
    /** 提示信息 */
    private String msg;
    /** 响应数据 */
    private T data;

    private R(ResultCode resultCode, T data) {
        this.code = resultCode.code();
        this.msg = resultCode.msg();
        this.data = data;
    }

    private R(ResultCode resultCode, String msg, T data) {
        this.code = resultCode.code();
        this.msg = msg;
        this.data = data;
    }

    private R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    // ==================== 成功响应 ====================

    public static <T> R<T> ok() {
        return new R<>(ResultCode.SUCCESS, null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(ResultCode.SUCCESS, data);
    }

    public static <T> R<T> ok(String msg, T data) {
        return new R<>(ResultCode.SUCCESS, msg, data);
    }

    // ==================== 失败响应 ====================

    /** 使用预定义 ResultCode */
    public static <T> R<T> fail(ResultCode resultCode) {
        return new R<>(resultCode, null);
    }

    /** 默认失败 */
    public static <T> R<T> fail() {
        return new R<>(ResultCode.FAIL, null);
    }

    /** 自定义失败消息（code 默认 500） */
    public static <T> R<T> fail(String msg) {
        return new R<>(ResultCode.FAIL.code(), msg, null);
    }

    /** 自定义 code + 消息（用于 ServiceException 等动态场景） */
    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null);
    }
}
