package com.miaopin.modules.ai.eval;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.ai.config.AiProperties;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;
import com.miaopin.modules.ai.service.impl.MockAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Phase 12B: 运行期失败兜底。
 *
 * 策略：
 * - {@code fallback-to-mock=true}：调 {@link MockAiService} 走同一次请求的逻辑，
 *   并在日志 warn 标记 aiErrorSummary（调用方可以选择合并到响应，但前端 DTO 暂未新增字段；
 *   12C 会把兜底标记写进 entity）。
 * - {@code fallback-to-mock=false}：抛 {@link BizException(BIZ_ERROR, "AI 服务暂不可用，请稍后重试")}，
 *   HTTP 200 + 业务码，前端可展示，不白屏。
 *
 * 注意：
 * - 不接受任何模型原始输出作为兜底输入，绝不把内容风险放大；
 * - 不修改 MockAiService 的行为（依然是关键词字典）。
 */
@Component
public class AiFallbackHandler {

    private static final Logger log = LoggerFactory.getLogger(AiFallbackHandler.class);

    private final MockAiService mockAiService;
    private final AiProperties props;

    public AiFallbackHandler(MockAiService mockAiService, AiProperties props) {
        this.mockAiService = mockAiService;
        this.props = props;
    }

    /**
     * analyze-description 失败时调用。
     */
    public AnalyzeDescriptionResp handleAnalyzeFailure(AnalyzeDescriptionReq request,
                                                      Throwable throwable,
                                                      AiContentFilter.FilterDecision decision) {
        String summary = errorSummary(throwable, decision);
        log.warn("DeepSeek analyze-description fallback: reason={}, fallback-to-mock={}",
                summary, props.isFallbackToMock());
        if (props.isFallbackToMock()) {
            return mockAiService.analyzeDescription(request);
        }
        throw new BizException(ErrorCode.BIZ_ERROR,
                "AI 服务暂不可用，请稍后重试：" + summary);
    }

    public FillFormResp handleFillFormFailure(FillFormReq request,
                                              Throwable throwable,
                                              AiContentFilter.FilterDecision decision) {
        String summary = errorSummary(throwable, decision);
        log.warn("DeepSeek fill-form fallback: reason={}, fallback-to-mock={}",
                summary, props.isFallbackToMock());
        if (props.isFallbackToMock()) {
            return mockAiService.fillForm(request);
        }
        throw new BizException(ErrorCode.BIZ_ERROR,
                "AI 服务暂不可用，请稍后重试：" + summary);
    }

    private static String errorSummary(Throwable throwable,
                                       AiContentFilter.FilterDecision decision) {
        if (decision != null && decision.blocked()) {
            return decision.reason() == null ? "filter" : decision.reason();
        }
        if (throwable == null) return "unknown";
        String name = throwable.getClass().getSimpleName();
        String msg = throwable.getMessage();
        if (msg == null || msg.isBlank()) return name;
        return msg.length() > 80 ? name + ":" + msg.substring(0, 80) : name + ":" + msg;
    }
}
