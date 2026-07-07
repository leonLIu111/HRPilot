package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 入职状态。PLAN §7.4 */
@Getter
public enum EntryStatusEnum {
    NOT_OFFERED("NOT_OFFERED", "未 Offer"),
    OFFERED("OFFERED", "已 Offer"),
    PENDING_JOIN("PENDING_JOIN", "待入职"),
    ONBOARDED("ONBOARDED", "已入职"),
    GAVE_UP("GAVE_UP", "放弃入职");

    private final String code;
    private final String label;

    EntryStatusEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static EntryStatusEnum of(String code) {
        for (EntryStatusEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 EntryStatus: " + code);
    }
}
