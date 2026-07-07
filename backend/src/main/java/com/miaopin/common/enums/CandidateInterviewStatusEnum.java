package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 候选人面试状态（主状态）。PLAN §7.2 */
@Getter
public enum CandidateInterviewStatusEnum {
    TO_SCREEN("TO_SCREEN", "待筛选"),
    TO_EVALUATE("TO_EVALUATE", "待评估"),
    EVALUATING("EVALUATING", "评估中"),
    FIRST_ROUND("FIRST_ROUND", "一面"),
    SECOND_ROUND("SECOND_ROUND", "二面"),
    THIRD_ROUND("THIRD_ROUND", "三面"),
    OFFER("OFFER", "Offer"),
    ONBOARDED("ONBOARDED", "已入职"),
    REJECTED("REJECTED", "已淘汰");

    private final String code;
    private final String label;

    CandidateInterviewStatusEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static CandidateInterviewStatusEnum of(String code) {
        for (CandidateInterviewStatusEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 CandidateInterviewStatus: " + code);
    }
}
