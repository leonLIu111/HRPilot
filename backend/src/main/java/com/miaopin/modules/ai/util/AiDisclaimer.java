package com.miaopin.modules.ai.util;

/**
 * AI 评估报告固定免责文案（Phase 8）。
 *
 * 合规边界（来自 PRD §7.3 + 用户提示）：
 * - AI 评估仅作为简历初筛与面试准备参考，最终决策由招聘团队结合面试表现、
 *   岗位需求与合规要求综合判断。
 * - 不得基于性别 / 年龄 / 民族 / 婚育 / 地域等敏感信息做歧视性评价。
 * - 不得输出"必须录用 / 必须淘汰"绝对判断。
 *
 * 该文案由前后端共用，保证每次报告生成结果可追溯、口径一致。
 */
public final class AiDisclaimer {

    private AiDisclaimer() {}

    public static final String TEXT =
            "AI 评估仅作为简历初筛和面试准备参考，最终决策需由招聘团队结合"
                    + "面试表现、岗位需求和合规要求综合判断。本报告基于候选人提交的"
                    + "简历文本与岗位要求生成，不涉及敏感个人信息；评级与建议不构成"
                    + "录用或淘汰的最终结论。";

    public static final String SHORT_TEXT =
            "AI 评估结果仅供参考，最终决策以招聘团队综合判断为准。";
}