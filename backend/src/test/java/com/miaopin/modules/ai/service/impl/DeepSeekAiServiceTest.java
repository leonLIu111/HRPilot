package com.miaopin.modules.ai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miaopin.common.exception.BizException;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;
import com.miaopin.modules.ai.eval.AiContentFilter;
import com.miaopin.modules.ai.eval.AiFallbackHandler;
import com.miaopin.modules.ai.eval.AiJsonExtractor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Phase 12D: DeepSeekAiService 单测，覆盖 fallback / filter / 异常三类路径。
 */
class DeepSeekAiServiceTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private DeepSeekAiService newService(ChatClient client, AiFallbackHandler fallback) {
        return new DeepSeekAiService(
                client,
                new AiJsonExtractor(mapper),
                new AiContentFilter(),
                fallback);
    }

    private AnalyzeDescriptionReq sampleReq() {
        AnalyzeDescriptionReq r = new AnalyzeDescriptionReq();
        r.setRequirementText("招聘 HRBP，5 年经验");
        return r;
    }

    @Test
    @DisplayName("happy path：合法 JSON → 解析成功，不触发 fallback")
    void happy_path_parses_response() {
        ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenReturn("{\"jobTitle\":\"HRBP\",\"jobCategory\":\"HR\","
                        + "\"recruitmentType\":\"SOCIAL_RECRUITMENT\","
                        + "\"tags\":[{\"type\":\"SKILL\",\"name\":\"员工关系\",\"confidence\":0.91}],"
                        + "\"needsHumanReview\":false}");
        AiFallbackHandler fb = mock(AiFallbackHandler.class);

        AnalyzeDescriptionResp resp = newService(client, fb).analyzeDescription(sampleReq());

        assertThat(resp.suggestedTitle()).isEqualTo("HRBP");
        assertThat(resp.jobCategory()).isEqualTo("HR");
        assertThat(resp.recruitmentType()).isEqualTo("SOCIAL_RECRUITMENT");
        assertThat(resp.tags()).hasSize(1);
        verify(fb, org.mockito.Mockito.never())
                .handleAnalyzeFailure(org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("ChatClient 抛异常 → fallback handler 调用")
    void chat_exception_falls_back() {
        ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenThrow(new RuntimeException("simulated network failure"));
        AiFallbackHandler fb = mock(AiFallbackHandler.class);
        AnalyzeDescriptionResp mockFallback = new AnalyzeDescriptionResp(
                "Fallback-Title", "OTHER", "SOCIAL_RECRUITMENT",
                "DRAFT", null, java.util.List.of());
        when(fb.handleAnalyzeFailure(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.isNull()))
                .thenReturn(mockFallback);

        AnalyzeDescriptionResp resp = newService(client, fb).analyzeDescription(sampleReq());

        assertThat(resp.suggestedTitle()).isEqualTo("Fallback-Title");
        verify(fb).handleAnalyzeFailure(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.isNull());
    }

    @Test
    @DisplayName("JSON 解析失败（非 JSON 输出）→ fallback handler 调用")
    void parse_error_falls_back() {
        ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenReturn("这是模型自由发挥的一句话，没有 JSON");
        AiFallbackHandler fb = mock(AiFallbackHandler.class);
        when(fb.handleAnalyzeFailure(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.isNull()))
                .thenReturn(new AnalyzeDescriptionResp(
                        "mock", "OTHER", "SOCIAL_RECRUITMENT",
                        "DRAFT", null, java.util.List.of()));

        AnalyzeDescriptionResp resp = newService(client, fb).analyzeDescription(sampleReq());

        assertThat(resp.suggestedTitle()).isEqualTo("mock");
        verify(fb).handleAnalyzeFailure(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.isNull());
    }

    @Test
    @DisplayName("filter 命中（年龄敏感词）→ fallback handler 调用")
    void filter_hit_falls_back() {
        ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenReturn("{\"jobTitle\":\"测试\","
                        + "\"requirements\":[\"年龄 25-35 岁，5 年经验\"]}");
        AiFallbackHandler fb = mock(AiFallbackHandler.class);
        when(fb.handleAnalyzeFailure(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new AnalyzeDescriptionResp(
                        "mock", "OTHER", "SOCIAL_RECRUITMENT",
                        "DRAFT", null, java.util.List.of()));

        AnalyzeDescriptionResp resp = newService(client, fb).analyzeDescription(sampleReq());

        assertThat(resp.suggestedTitle()).isEqualTo("mock");
        verify(fb).handleAnalyzeFailure(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("null 入参必须抛 BizException(BAD_REQUEST)")
    void invalid_request_throws() {
        ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        AiFallbackHandler fb = mock(AiFallbackHandler.class);

        assertThatThrownBy(() -> newService(client, fb).analyzeDescription(null))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("requirementText");

        AnalyzeDescriptionReq blank = new AnalyzeDescriptionReq();
        blank.setRequirementText("   ");
        assertThatThrownBy(() -> newService(client, fb).analyzeDescription(blank))
                .isInstanceOf(BizException.class);
    }

    @Test
    @DisplayName("fill-form happy path 不抛异常")
    void fill_form_happy_path() {
        ChatClient client = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(client.prompt().system(anyString()).user(anyString())
                .call().content())
                .thenReturn("{\"jobTitle\":\"HRBP\","
                        + "\"responsibilities\":[\"负责员工关系管理\"],"
                        + "\"requirements\":[\"5 年 HRBP 经验\"],"
                        + "\"salaryMin\":15000,\"salaryMax\":25000,"
                        + "\"department\":\"人力资源部\"}");
        AiFallbackHandler fb = mock(AiFallbackHandler.class);

        FillFormReq req = new FillFormReq();
        req.setRequirementText("招聘 HRBP，5 年经验");

        FillFormResp resp = newService(client, fb).fillForm(req);
        assertThat(resp.suggestedTitle()).isEqualTo("HRBP");
        assertThat(resp.salaryMin()).isEqualTo(15000);
        assertThat(resp.department()).isEqualTo("人力资源部");
        verify(fb, org.mockito.Mockito.never())
                .handleFillFormFailure(org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any());
    }
}
