package com.miaopin.modules.ai.converter;

import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.AiReportStatusEnum;
import com.miaopin.common.enums.RiskLevelEnum;
import com.miaopin.modules.ai.dto.AiReportResp;
import com.miaopin.modules.ai_evaluation_report.entity.AiEvaluationReportEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 12C: ReportConverter 单测。
 *
 * 验证：
 * - 12C 6 元字段正确映射到 AiReportResp；
 * - 旧数据记录（12C 之前写入，6 字段为默认）也能完整构造 Resp，不崩。
 */
class ReportConverterTest {

    @Test
    @DisplayName("12C 元字段正确映射")
    void maps_ai_metadata_fields() {
        AiEvaluationReportEntity e = new AiEvaluationReportEntity();
        e.setId(42L);
        e.setReportNo("REP-20260708-AAAAAA");
        e.setCandidateId(1L);
        e.setJobId(2L);
        e.setScore(80);
        e.setGrade(AiGradeEnum.B);
        e.setConclusion(AiConclusionEnum.RECOMMEND);
        e.setMatchRate(78);
        e.setResumeCredibility(82);
        e.setRiskLevel(RiskLevelEnum.LOW_MID);
        e.setRadarJson("{\"经验匹配\":75}");
        e.setAnalysisJson("{\"strengths\":[],\"risks\":[],\"tips\":[]}");
        e.setStatus(AiReportStatusEnum.SUCCESS);
        e.setModelVersion("deepseek-v1");
        e.setAiProvider("deepseek");
        e.setAiModel("deepseek-v3");
        e.setAiGenerated(true);
        e.setFallbackUsed(false);
        e.setNeedsHumanReview(true);
        e.setAiErrorSummary(null);

        AiReportResp r = ReportConverter.toResp(e, null, null);
        assertThat(r.aiProvider()).isEqualTo("deepseek");
        assertThat(r.aiModel()).isEqualTo("deepseek-v3");
        assertThat(r.aiGenerated()).isTrue();
        assertThat(r.fallbackUsed()).isFalse();
        assertThat(r.needsHumanReview()).isTrue();
        assertThat(r.aiErrorSummary()).isNull();
        assertThat(r.disclaimer()).contains("AI 评估");
    }

    @Test
    @DisplayName("旧数据（12C 之前）6 字段为默认时也能转换")
    void legacy_compatibility() {
        AiEvaluationReportEntity legacy = new AiEvaluationReportEntity();
        legacy.setId(1L);
        legacy.setReportNo("REP-OLD");
        legacy.setCandidateId(7L);
        legacy.setJobId(3L);
        legacy.setScore(60);
        legacy.setGrade(AiGradeEnum.C);
        legacy.setConclusion(AiConclusionEnum.CAUTIOUS_RECOMMEND);
        legacy.setMatchRate(55);
        legacy.setResumeCredibility(60);
        legacy.setRiskLevel(RiskLevelEnum.MID);
        legacy.setRadarJson("{}");
        legacy.setAnalysisJson("{\"strengths\":[],\"risks\":[],\"tips\":[]}");
        legacy.setStatus(AiReportStatusEnum.SUCCESS);
        legacy.setModelVersion("mock-v1");

        AiReportResp r = ReportConverter.toResp(legacy, null, null);
        assertThat(r.aiProvider()).isNull();
        assertThat(r.aiModel()).isNull();
        assertThat(r.aiGenerated()).isFalse();
        assertThat(r.fallbackUsed()).isFalse();
        assertThat(r.needsHumanReview()).isTrue();
        assertThat(r.aiErrorSummary()).isNull();
    }
}
