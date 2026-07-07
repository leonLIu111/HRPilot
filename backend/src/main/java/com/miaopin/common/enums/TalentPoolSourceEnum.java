package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/**
 * 人才池入库来源（Phase 9）。
 */
@Getter
public enum TalentPoolSourceEnum {
    CANDIDATE("CANDIDATE", "候选人移入"),
    INTERVIEW("INTERVIEW", "面试流转"),
    AI_POOL("AI_POOL", "AI 报告入库");

    private final String code;
    private final String label;

    TalentPoolSourceEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static TalentPoolSourceEnum of(String code) {
        for (TalentPoolSourceEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 TalentPoolSource: " + code);
    }
}