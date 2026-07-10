package com.miaopin.modules.ai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.AiReportStatusEnum;
import com.miaopin.modules.ai.config.AiProperties;
import com.miaopin.modules.ai.eval.AiJsonExtractor;
import com.miaopin.modules.ai.eval.EvaluationRequest;
import com.miaopin.modules.ai.eval.EvaluationResult;
import com.miaopin.modules.ai.service.AiEvaluationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Phase 12D: DeepSeekEvaluationService 单测。
 *
 * 覆盖：happy path / ChatClient 异常 / 硬性结论 filter 命中 / JSON 解析失败。
 */
class DeepSeekEvaluationServiceTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private ChatClient client;
    private AiProperties props;
    private AiEvaluationService svc;

    @BeforeEach
    void setUp() {
        client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        props = new AiProperties();
        props.setProvider("deepseek");
        props.setFallbackToMock(true);
        svc = new DeepSeekEvaluationService(
                client, new AiJsonExtractor(mapper), props);
    }

    private EvaluationRequest req() {
        return EvaluationRequest.of(1L, "李四", 2L, "HRBP",
                "负责员工关系", "5 年经验", "");
    }

    @Test
    @DisplayName("happy path：合法 JSON → EvaluationResult 字段映射正确")
    void happy_path() {
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenReturn("""
                        {
                          "overallScore": 82,
                          "grade": "B",
                          "recommendation": "RECOMMEND",
                          "matchSummary": "整体匹配",
                          "competencyScores": {
                            "skillMatch": 80, "experienceMatch": 85,
                            "communication": 78, "stability": 75, "cultureFit": 76
                          },
                          "advantages": ["5 年经验"],
                          "risks": ["管理规模待验证"],
                          "interviewSuggestions": ["追问团队管理案例"],
                          "radar": {
                            "经验匹配": 85, "岗位技能": 80,
                            "数据分析能力": 60, "团队管理": 70,
                            "业务理解": 80, "文化匹配": 78
                          },
                          "needsHumanReview": false
                        }
                        """);

        EvaluationResult r = svc.evaluate(req());

        assertThat(r.grade()).isEqualTo(AiGradeEnum.B);
        assertThat(r.conclusion()).isEqualTo(AiConclusionEnum.RECOMMEND);
        assertThat(r.score()).isEqualTo(82);
        assertThat(r.aiProvider()).isEqualTo("deepseek");
        assertThat(r.aiGenerated()).isTrue();
        assertThat(r.fallbackUsed()).isFalse();
        assertThat(r.needsHumanReview()).isFalse();
        assertThat(r.aiErrorSummary()).isNull();
        assertThat(r.disclaimer()).contains("AI 评估");
    }

    @Test
    @DisplayName("ChatClient 抛异常 → 走 MockEvaluationService 兜底 + 元字段标记")
    void chat_exception_falls_back() {
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenThrow(new RuntimeException("simulated timeout"));

        EvaluationResult r = svc.evaluate(req());
        assertThat(r.aiGenerated()).isTrue();
        assertThat(r.fallbackUsed()).isTrue();
        assertThat(r.needsHumanReview()).isTrue();
        assertThat(r.aiErrorSummary()).contains("simulated");
        assertThat(r.aiProvider()).isEqualTo("deepseek");
        assertThat(r.grade()).isNotNull();
        assertThat(r.score()).isNotNull();
    }

    @Test
    @DisplayName("filter 命中（硬性结论 '必须录用'）→ fallback")
    void hard_verdict_filter_falls_back() {
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenReturn("""
                        {
                          "overallScore": 95,
                          "grade": "A",
                          "recommendation": "STRONGLY_RECOMMEND",
                          "matchSummary": "候选人张三必须录用，建议立即发 offer",
                          "competencyScores": {"skillMatch":90,"experienceMatch":90,
                            "communication":90,"stability":90,"cultureFit":90},
                          "advantages": ["能力强"],
                          "risks": [],
                          "interviewSuggestions": [],
                          "radar": {"经验匹配":90,"岗位技能":90,"数据分析能力":90,
                                    "团队管理":90,"业务理解":90,"文化匹配":90},
                          "needsHumanReview": true
                        }
                        """);

        EvaluationResult r = svc.evaluate(req());

        assertThat(r.aiGenerated()).isTrue();
        assertThat(r.fallbackUsed()).isTrue();
        assertThat(r.aiErrorSummary()).contains("hard verdict");
        assertThat(r.aiProvider()).isEqualTo("deepseek");
        assertThat(r.analysisJson()).doesNotContain("必须录用");
    }

    @Test
    @DisplayName("JSON 解析失败 → fallback")
    void parse_error_falls_back() {
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenReturn("模型没说话。");

        EvaluationResult r = svc.evaluate(req());

        assertThat(r.fallbackUsed()).isTrue();
        assertThat(r.aiErrorSummary()).isNotNull();
        assertThat(r.aiProvider()).isEqualTo("deepseek");
        assertThat(r.status()).isEqualTo(AiReportStatusEnum.SUCCESS);
    }
}
