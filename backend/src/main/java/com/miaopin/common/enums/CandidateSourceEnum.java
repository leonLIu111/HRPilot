package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 候选人来源。PLAN §7.2 */
@Getter
public enum CandidateSourceEnum {
    IMPORT("IMPORT", "手工导入"),
    BOSS("BOSS", "Boss 直聘"),
    ZHILIAN("ZHILIAN", "智联招聘"),
    LIEPIN("LIEPIN", "猎聘"),
    AI_POOL("AI_POOL", "AI 报告入库");

    private final String code;
    private final String label;

    CandidateSourceEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static CandidateSourceEnum of(String code) {
        for (CandidateSourceEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 CandidateSource: " + code);
    }
}
