package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 岗位类别（用户提示词新增，PLAN §8.1 用 VARCHAR，按枚举化收敛）。 */
@Getter
public enum JobCategoryEnum {
    TECH("TECH", "技术"),
    PRODUCT("PRODUCT", "产品"),
    DESIGN("DESIGN", "设计"),
    MARKETING("MARKETING", "市场"),
    SALES("SALES", "销售"),
    HR("HR", "人力资源"),
    OPERATION("OPERATION", "运营"),
    OTHER("OTHER", "其他");

    private final String code;
    private final String label;

    JobCategoryEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static JobCategoryEnum of(String code) {
        for (JobCategoryEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 JobCategory: " + code);
    }
}
