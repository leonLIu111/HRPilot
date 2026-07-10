package com.miaopin.modules.ai.eval;

import com.miaopin.common.exception.BizException;
import com.miaopin.modules.ai.config.AiProperties;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Phase 12B: AiFallbackHandler 单测。
 */
class AiFallbackHandlerTest {

    private AiProperties propsTrue;
    private AiProperties propsFalse;

    @BeforeEach
    void setUp() {
        propsTrue = new AiProperties();
        propsTrue.setProvider("deepseek");
        propsTrue.setFallbackToMock(true);
        propsFalse = new AiProperties();
        propsFalse.setProvider("deepseek");
        propsFalse.setFallbackToMock(false);
    }

    @Test
    @DisplayName("fallback-to-mock=true 时降级到 MockAiService")
    void fallback_to_mock_runs_mock() {
        AiFallbackHandler handler = new AiFallbackHandler(propsTrue);
        AnalyzeDescriptionResp resp = handler.handleAnalyzeFailure(
                req("招聘 HRBP，5 年经验"),
                new AiJsonParseException("json parse error"),
                null);
        assertThat(resp.suggestedTitle()).isNotBlank();
    }

    @Test
    @DisplayName("fallback-to-mock=false 时抛 BizException")
    void fallback_to_mock_false_throws() {
        AiFallbackHandler handler = new AiFallbackHandler(propsFalse);
        assertThatThrownBy(() -> handler.handleAnalyzeFailure(
                req("招聘 HRBP"),
                new AiJsonParseException("json parse error"),
                null))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("AI 服务暂不可用");
    }

    @Test
    @DisplayName("fill-form 失败但 fallback=true 走 Mock（filter 路径）")
    void fallback_fill_form_runs_mock() {
        AiFallbackHandler handler = new AiFallbackHandler(propsTrue);
        FillFormResp resp = handler.handleFillFormFailure(
                fillReq("招聘 HRBP"),
                null,
                new AiContentFilter.FilterDecision(true, "filter: sensitive", true));
        assertThat(resp).isNotNull();
        assertThat(resp.jobCategory()).isNotBlank();
    }

    @Test
    @DisplayName("fill-form 失败且 fallback=false 抛 BizException（filter 路径）")
    void fallback_fill_form_false_throws() {
        AiFallbackHandler handler = new AiFallbackHandler(propsFalse);
        assertThatThrownBy(() -> handler.handleFillFormFailure(
                fillReq("招聘 HRBP"),
                null,
                new AiContentFilter.FilterDecision(true, "filter: sensitive", true)))
                .isInstanceOf(BizException.class)
                .hasMessageContaining("filter");
    }

    private static AnalyzeDescriptionReq req(String text) {
        AnalyzeDescriptionReq r = new AnalyzeDescriptionReq();
        r.setRequirementText(text);
        return r;
    }

    private static FillFormReq fillReq(String text) {
        FillFormReq r = new FillFormReq();
        r.setRequirementText(text);
        return r;
    }
}
