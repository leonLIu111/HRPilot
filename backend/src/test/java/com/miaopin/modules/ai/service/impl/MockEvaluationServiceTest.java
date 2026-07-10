package com.miaopin.modules.ai.service.impl;

import com.miaopin.modules.ai.eval.EvaluationRequest;
import com.miaopin.modules.ai.eval.EvaluationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 12C: MockEvaluationService 单测。
 */
class MockEvaluationServiceTest {

    private final MockEvaluationService service = new MockEvaluationService();

    @Test
    @DisplayName("同一对 (candidateId, jobId) 多次评估派生结果稳定")
    void stable_seed() {
        EvaluationRequest req = EvaluationRequest.of(
                17L, "李四", 5L, "HRBP", "负责员工关系", "5 年经验", "");
        EvaluationResult a = service.evaluate(req);
        EvaluationResult b = service.evaluate(req);
        assertThat(a.grade()).isEqualTo(b.grade());
        assertThat(a.score()).isEqualTo(b.score());
        assertThat(a.riskLevel()).isEqualTo(b.riskLevel());
        assertThat(a.conclusion()).isEqualTo(b.conclusion());
    }

    @Test
    @DisplayName("Mock 模式元信息正确")
    void mock_metadata() {
        EvaluationResult r = service.evaluate(
                EvaluationRequest.of(1L, "A", 2L, "B", "d", "r", ""));
        assertThat(r.aiProvider()).isEqualTo("mock");
        assertThat(r.aiModel()).isEqualTo("mock-v1");
        assertThat(r.aiGenerated()).isFalse();
        assertThat(r.fallbackUsed()).isFalse();
        assertThat(r.needsHumanReview()).isTrue();
        assertThat(r.aiErrorSummary()).isNull();
        assertThat(r.status().name()).isEqualTo("SUCCESS");
        assertThat(r.disclaimer()).contains("AI 评估");
    }

    @Test
    @DisplayName("candidateId 或 jobId 为空抛 IllegalArgumentException")
    void invalid_request_throws() {
        EvaluationRequest bad = EvaluationRequest.of(null, "x",
                1L, "y", "z", "q", "");
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class, () -> service.evaluate(bad));
    }
}
