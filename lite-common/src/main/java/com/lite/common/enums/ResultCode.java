package com.lite.common.enums;

/**
 * 统一响应码枚举
 */
public enum ResultCode {

    /** 成功 */
    SUCCESS(200, "操作成功"),

    /** 未登录 / Token 过期 */
    UNAUTHORIZED(401, "未登录或Token已过期"),

    /** 无权限 */
    FORBIDDEN(403, "权限不足"),

    /** 参数校验失败 */
    BAD_REQUEST(400, "参数校验失败"),

    /** 系统异常 */
    ERROR(500, "系统异常，请联系管理员"),

    /** 业务失败 */
    FAIL(500, "操作失败"),

    /** 登录失败 */
    LOGIN_FAIL(500, "用户名或密码错误"),

    /** 账号停用 */
    ACCOUNT_DISABLED(500, "账号已停用"),

    /** 查询成功 */
    QUERY_SUCCESS(200, "查询成功");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int code() {
        return code;
    }

    public String msg() {
        return msg;
    }
}
