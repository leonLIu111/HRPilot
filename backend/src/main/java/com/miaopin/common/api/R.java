package com.miaopin.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.miaopin.common.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> {

    private int code;
    private String message;
    private T data;
    private String traceId;

    public static <T> R<T> ok() {
        return new R<>(0, "ok", null, null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(0, "ok", data, null);
    }

    public static <T> R<T> ok(String message, T data) {
        return new R<>(0, message, data, null);
    }

    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message, null, null);
    }

    public static <T> R<T> fail(ErrorCode errorCode) {
        return new R<>(errorCode.getCode(), errorCode.getDefaultMessage(), null, null);
    }

    public static <T> R<T> fail(ErrorCode errorCode, String message) {
        return new R<>(errorCode.getCode(), message, null, null);
    }
}
