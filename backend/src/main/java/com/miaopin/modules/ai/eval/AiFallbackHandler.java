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
 * - {@code fallback-to-mock=true}：现场 {@code new MockAiService()} 走同一次请求逻辑；
 *   这样该类在 deepseek 模式下不依赖任何 Mock Bean 注入，启动不冲突。
 * - {@code fallback-to-mock=false}：抛 {@link BizException(BIZ_ERROR, "AI 服务暂不可用，请稍后重试")}。
 *
 * 不做的事：
 * - 不持有 MockAiService Bean 引用（避免 provider=deepseek 模式下启动失败）；
 * - 不依赖模型原始输出作为兜底输入。
 */
@Component
public class AiFallbackHandler {

    private static final Logger log = LoggerFactory.getLogger(AiFallbackHandler.class);

    private final AiProperties props;

    public AiFallbackHandler(AiProperties props) {
        this.props = props;
    }

    public AnalyzeDescriptionResp handleAnalyzeFailure(AnalyzeDescriptionReq request,
                                                      Throwable throwable,
                                                      AiContentFilter.FilterDecision decision) {
        String summary = errorSummary(throwable, decision);
        log.warn("DeepSeek analyze-description fallback: reason={}, fallback-to-mock={}",
                summary, props.isFallbackToMock());
        if (props.isFallbackToMock()) {
            return new MockAiService().analyzeDescription(request);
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
            return new MockAiService().fillForm(request);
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
