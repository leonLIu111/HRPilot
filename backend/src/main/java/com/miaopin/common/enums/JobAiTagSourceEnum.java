package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 岗位 AI 标签来源。PLAN §7.1 */
@Getter
public enum JobAiTagSourceEnum {
    AI("AI", "AI 推理"),
    MANUAL("MANUAL", "人工选择"),
    CUSTOM("CUSTOM", "自定义");

    private final String code;
    private final String label;

    JobAiTagSourceEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static JobAiTagSourceEnum of(String code) {
        for (JobAiTagSourceEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 JobAiTagSource: " + code);
    }
}
