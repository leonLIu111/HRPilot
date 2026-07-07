package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 人才池状态。PLAN §7.2 */
@Getter
public enum PoolStatusEnum {
    IN_POOL("IN_POOL", "在库"),
    NOT_IN_POOL("NOT_IN_POOL", "不在库");

    private final String code;
    private final String label;

    PoolStatusEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static PoolStatusEnum of(String code) {
        for (PoolStatusEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 PoolStatus: " + code);
    }
}
