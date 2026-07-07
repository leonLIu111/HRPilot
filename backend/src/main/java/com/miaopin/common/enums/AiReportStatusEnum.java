package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** AI 评估报告状态。PLAN §7.3 */
@Getter
public enum AiReportStatusEnum {
    NOT_EVALUATED("NOT_EVALUATED", "未评估"),
    EVALUATING("EVALUATING", "评估中"),
    SUCCESS("SUCCESS", "评估成功"),
    FAILED("FAILED", "评估失败");

    private final String code;
    private final String label;

    AiReportStatusEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static AiReportStatusEnum of(String code) {
        for (AiReportStatusEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 AiReportStatus: " + code);
    }
}
