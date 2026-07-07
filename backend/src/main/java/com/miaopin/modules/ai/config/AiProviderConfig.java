package com.miaopin.modules.ai.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Phase 12A: AI Provider 启动期校验。
 *
 * 行为：
 * - provider=mock：不依赖 API Key，正常启动；
 * - provider=deepseek：若 {@code spring.ai.dashscope.api-key} 为空字符串 / 为空，启动期直接抛
 *   IllegalStateException，错误信息明确包含：
 *     "AI_DASHSCOPE_API_KEY is required when miaopin.ai.provider=deepseek"
 * - 直接读 Spring {@link Environment}，值由 application.yml 中的
 *   {@code ${AI_DASHSCOPE_API_KEY:}} 占位符解析；这样在测试里也能用
 *   {@code SpringApplication.setDefaultProperties(...)} 直接覆盖，不依赖
 *   {@link AiProperties}（{@code @ConfigurationProperties}）绑定时机。
 * - AiProperties 仍保留给运行期读取（如 DeepSeekAiService/DeepSeekEvaluationService），
 *   后续阶段会通过 @EnableConfigurationProperties 在其它配置类上开启。
 *
 * 不做的事（留待 12B/12C）：
 * - 不在此声明 ChatClient Bean（依赖 Spring AI Alibaba 自动装配的 DashScopeChatModel，
 *   在 provider=deepseek 时由 spring-ai-alibaba-autoconfigure-dashscope 提供）；
 * - 不做运行期调用 / 解析 / fallback。
 */
@Configuration
public class AiProviderConfig {

    private static final Logger log = LoggerFactory.getLogger(AiProviderConfig.class);

    private static final String DEEPSEEK_API_KEY_PROPERTY = "spring.ai.dashscope.api-key";
    private static final String DEEPSEEK_MODEL_PROPERTY = "spring.ai.dashscope.chat.options.model";
    private static final String PROVIDER_PROPERTY = "miaopin.ai.provider";
    private static final String DEFAULT_MODEL = "deepseek-v3";

    public AiProviderConfig(Environment env) {
        String provider = normalizedProvider(env.getProperty(PROVIDER_PROPERTY));
        if ("deepseek".equals(provider)) {
            String apiKey = env.getProperty(DEEPSEEK_API_KEY_PROPERTY);
            if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException(
                        "AI_DASHSCOPE_API_KEY is required when miaopin.ai.provider=deepseek");
            }
            log.info("AI provider=deepseek startup validated (key present, model={})",
                    env.getProperty(DEEPSEEK_MODEL_PROPERTY, DEFAULT_MODEL));
        } else {
            log.info("AI provider=mock startup validated (no Key required, model ignored)");
        }
    }

    private static String normalizedProvider(String raw) {
        return raw == null ? "mock" : raw.trim().toLowerCase();
    }
}
