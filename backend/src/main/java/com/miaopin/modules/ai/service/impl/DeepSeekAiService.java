package com.miaopin.modules.ai.service.impl;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;
import com.miaopin.modules.ai.service.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Phase 12A: DeepSeek Provider 的 Bean 骨架（仅占位，不实现真实调用）。
 *
 * 本类存在的目的：
 * - 与 MockAiService 互斥：META-INF/Configuration 自动装配时只会有一个 AiService Bean；
 * - 启动期校验由 {@link com.miaopin.modules.ai.config.AiProviderConfig} 承担（缺 API Key 启动失败）；
 * - 运行期调用必须抛明确业务错误，绝不静默降级到 Mock；用户误以为 DeepSeek 已接通，
 *   这与项目合规边界矛盾。
 *
 * 行为：
 * - analyzeDescription / fillForm 直接抛 BizException(BIZ_ERROR, ...)，
 *   HTTP 200 + bizCode，前端可展示，不会白屏；
 * - 真实 ChatClient 调用留到 Phase 12B 实现；
 * - fallback-to-mock 行为也留到 Phase 12B（连同 AiJsonExtractor / AiContentFilter / AiFallbackHandler 一起做）。
 *
 * 不做的事：
 * - 不注入 ChatClient / ChatModel / DashScope 配置；
 * - 不调用真实大模型；
 * - 不修改 AiJobController；
 * - 不修改任何 DTO。
 */
@Service
@ConditionalOnProperty(prefix = "miaopin.ai", name = "provider",
        havingValue = "deepseek")
public class DeepSeekAiService implements AiService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekAiService.class);

    @Override
    public AnalyzeDescriptionResp analyzeDescription(AnalyzeDescriptionReq request) {
        log.warn("DeepSeek provider infrastructure is ready, but real invocation will be implemented in Phase 12B");
        throw new BizException(ErrorCode.BIZ_ERROR,
                "DeepSeek provider infrastructure is ready, but real invocation will be implemented in Phase 12B");
    }

    @Override
    public FillFormResp fillForm(FillFormReq request) {
        log.warn("DeepSeek provider infrastructure is ready, but real invocation will be implemented in Phase 12B");
        throw new BizException(ErrorCode.BIZ_ERROR,
                "DeepSeek provider infrastructure is ready, but real invocation will be implemented in Phase 12B");
    }
}
