package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** AI 评估等级。PLAN §7.3 */
@Getter
public enum AiGradeEnum {
    A("A", "A 强匹配"),
    B("B", "B 基本匹配"),
    C("C", "C 弱匹配"),
    D("D", "D 明显不匹配");

    private final String code;
    private final String label;

    AiGradeEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static AiGradeEnum of(String code) {
        for (AiGradeEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 AiGrade: " + code);
    }
}
