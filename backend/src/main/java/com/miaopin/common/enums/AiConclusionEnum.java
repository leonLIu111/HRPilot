package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/** AI 评估结论。PLAN §7.3 */
@Getter
public enum AiConclusionEnum {
    STRONGLY_RECOMMEND("STRONGLY_RECOMMEND", "强烈推荐"),
    RECOMMEND("RECOMMEND", "建议推进"),
    CAUTIOUS_RECOMMEND("CAUTIOUS_RECOMMEND", "谨慎推进"),
    NOT_RECOMMEND_YET("NOT_RECOMMEND_YET", "暂不建议推进"),
    NOT_RECOMMEND("NOT_RECOMMEND", "不推荐");

    private final String code;
    private final String label;

    AiConclusionEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static AiConclusionEnum of(String code) {
        for (AiConclusionEnum v : values()) if (v.code.equals(code)) return v;
        throw new BizException(ErrorCode.NOT_FOUND, "未知 AiConclusion: " + code);
    }
}
