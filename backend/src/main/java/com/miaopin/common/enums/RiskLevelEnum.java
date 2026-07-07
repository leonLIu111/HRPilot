package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** AI 评估风险等级。PLAN §7.3 */
@Getter
public enum RiskLevelEnum {
    LOW("LOW", "低"),
    LOW_MID("LOW_MID", "中低"),
    MID("MID", "中"),
    MID_HIGH("MID_HIGH", "中高"),
    HIGH("HIGH", "高");

    private final String code;
    private final String label;

    RiskLevelEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static RiskLevelEnum of(String code) {
        for (RiskLevelEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 RiskLevel: " + code);
    }
}
