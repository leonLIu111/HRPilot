package com.miaopin.modules.ai.eval;

import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.AiReportStatusEnum;
import com.miaopin.common.enums.RiskLevelEnum;

/**
 * Phase 12C: 评估结果（Provider 中性）。
 *
 * 同时承载业务字段（grade/score/...）+ AI 元信息（provider/model/aiGenerated/
 * fallbackUsed/needsHumanReview/aiErrorSummary）+ 免责声明，与 entity
 * {@code AiEvaluationReportEntity} 同形但不直接耦合。
 *
 * 不做的事：
 * - 不持有 prompt 原文 / 简历原文；
 * - 不持有 ChatClient / ChatModel 等 Bean。
 */
public record EvaluationResult(
        AiGradeEnum grade,
        Integer score,
        AiConclusionEnum conclusion,
        Integer matchRate,
        Integer resumeCredibility,
        RiskLevelEnum riskLevel,
        /** Phase 8 6 维雷达；保持键名与 MockReportComposer 一致。 */
        java.util.Map<String, Integer> radar,
        /** Phase 8 富结构化 {strengths,risks,tips}。 */
        String analysisJson,
        AiReportStatusEnum status,
        String modelVersion,

        String aiProvider,
        String aiModel,
        boolean aiGenerated,
        boolean fallbackUsed,
        boolean needsHumanReview,
        String aiErrorSummary,

        String disclaimer
) {

    /** 静态工厂：自动补充 disclaimer = {@code AiDisclaimer.TEXT}。 */
    public static EvaluationResult of(
            AiGradeEnum grade,
            Integer score,
            AiConclusionEnum conclusion,
            Integer matchRate,
            Integer resumeCredibility,
            RiskLevelEnum riskLevel,
            java.util.Map<String, Integer> radar,
            String analysisJson,
            AiReportStatusEnum status,
            String modelVersion,
            String aiProvider,
            String aiModel,
            boolean aiGenerated,
            boolean fallbackUsed,
            boolean needsHumanReview,
            String aiErrorSummary) {
        return new EvaluationResult(grade, score, conclusion, matchRate, resumeCredibility,
                riskLevel, radar, analysisJson, status, modelVersion,
                aiProvider, aiModel, aiGenerated, fallbackUsed, needsHumanReview,
                aiErrorSummary, com.miaopin.modules.ai.util.AiDisclaimer.TEXT);
    }
}
