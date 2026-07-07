package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 招聘类型。PLAN §7.1 */
@Getter
public enum RecruitTypeEnum {
    SOCIAL_RECRUITMENT("SOCIAL_RECRUITMENT", "社招"),
    CAMPUS_RECRUITMENT("CAMPUS_RECRUITMENT", "校招"),
    REFERRAL("REFERRAL", "内推"),
    OUTSOURCING("OUTSOURCING", "外包"),
    INTERNSHIP("INTERNSHIP", "实习");

    private final String code;
    private final String label;

    RecruitTypeEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static RecruitTypeEnum of(String code) {
        for (RecruitTypeEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 RecruitType: " + code);
    }
}
