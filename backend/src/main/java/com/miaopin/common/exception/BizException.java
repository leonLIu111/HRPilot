package com.miaopin.common.exception;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {

    private final String bizCode;
    private final int errorCode;
    private final int httpStatus;

    public BizException(String bizCode, String message) {
        super(message);
        this.bizCode = bizCode;
        this.errorCode = 30001;
        this.httpStatus = 400;
    }

    public BizException(String bizCode, String message, int httpStatus) {
        super(message);
        this.bizCode = bizCode;
        this.errorCode = httpStatus * 1000 + 1;
        this.httpStatus = httpStatus;
    }

    public BizException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.bizCode = errorCode.name();
        this.errorCode = errorCode.getCode();
        this.httpStatus = errorCode.getHttpStatus();
    }

    public BizException(ErrorCode errorCode, String message) {
        super(message);
        this.bizCode = errorCode.name();
        this.errorCode = errorCode.getCode();
        this.httpStatus = errorCode.getHttpStatus();
    }

    public BizException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.bizCode = errorCode.name();
        this.errorCode = errorCode.getCode();
        this.httpStatus = errorCode.getHttpStatus();
    }

    public static BizException of(ErrorCode errorCode) {
        return new BizException(errorCode);
    }

    public static BizException of(ErrorCode errorCode, String message) {
        return new BizException(errorCode, message);
    }
}