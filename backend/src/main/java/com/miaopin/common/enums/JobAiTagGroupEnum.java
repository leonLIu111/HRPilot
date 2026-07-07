package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** 岗位 AI 标签分组。PLAN §7.1（注意：用户提示词叫 COMPETENCY，PLAN 叫 GENERAL，按 PLAN 锁定） */
@Getter
public enum JobAiTagGroupEnum {
    SKILL("SKILL", "技能"),
    EXPERIENCE("EXPERIENCE", "经验"),
    GENERAL("GENERAL", "通用能力");

    private final String code;
    private final String label;

    JobAiTagGroupEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static JobAiTagGroupEnum of(String code) {
        for (JobAiTagGroupEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 JobAiTagGroup: " + code);
    }
}
