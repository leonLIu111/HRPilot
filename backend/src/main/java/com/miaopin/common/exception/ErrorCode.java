package com.miaopin.common.exception;

import lombok.Getter;

/**
 * 业务错误码。
 * code：业务侧错误码（0 为成功，>0 为业务错误，5xxxx 为系统错误）；
 * httpStatus：建议返回的 HTTP 状态码；
 * defaultMessage：默认文案，可被 BizException 构造时覆盖。
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, 200, "ok"),

    // 通用 1xxxx
    BAD_REQUEST(10001, 400, "请求参数错误"),
    VALIDATION_FAILED(10002, 400, "参数校验失败"),
    MISSING_PARAMETER(10003, 400, "缺少必填参数"),
    TYPE_MISMATCH(10004, 400, "参数类型不正确"),
    BODY_NOT_READABLE(10005, 400, "请求体格式错误"),

    // 资源 2xxxx
    NOT_FOUND(20001, 404, "资源不存在"),
    ALREADY_EXISTS(20002, 409, "资源已存在"),

    // 业务 3xxxx
    BIZ_ERROR(30001, 400, "业务异常"),

    // 权限 4xxxx
    FORBIDDEN(40001, 403, "无权限访问"),
    UNAUTHORIZED(40002, 401, "未登录"),

    // 系统 5xxxx
    INTERNAL_ERROR(50001, 500, "服务器内部错误");

    private final int code;
    private final int httpStatus;
    private final String defaultMessage;

    ErrorCode(int code, int httpStatus, String defaultMessage) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }
}