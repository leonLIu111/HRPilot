package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 工作类型。PLAN §7.1 */
@Getter
public enum WorkTypeEnum {
    FULL_TIME("FULL_TIME", "全职"),
    PART_TIME("PART_TIME", "兼职"),
    INTERNSHIP("INTERNSHIP", "实习");

    private final String code;
    private final String label;

    WorkTypeEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static WorkTypeEnum of(String code) {
        for (WorkTypeEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 WorkType: " + code);
    }
}
