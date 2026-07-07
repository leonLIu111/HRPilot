package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 面试状态。PLAN §7.4 */
@Getter
public enum InterviewStatusEnum {
    TO_SCHEDULE("TO_SCHEDULE", "待安排"),
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    DONE("DONE", "已完成"),
    REJECTED("REJECTED", "已淘汰");

    private final String code;
    private final String label;

    InterviewStatusEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static InterviewStatusEnum of(String code) {
        for (InterviewStatusEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 InterviewStatus: " + code);
    }
}
