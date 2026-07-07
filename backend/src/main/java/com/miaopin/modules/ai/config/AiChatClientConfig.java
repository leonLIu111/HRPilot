package com.miaopin.modules.ai.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Phase 12B: 在 provider=deepseek 时手动构造 ChatClient Bean，
 * 不依赖 {@code spring-ai-alibaba-autoconfigure-dashscope} 的 auto-configuration。
 *
 * 为什么手动 @Bean：
 * - DashScopeChatAutoConfiguration 在 API Key 为空时会 fail-fast（Assert.hasText），
 *   且类上没有 {@code @ConditionalOnProperty(prefix="spring.ai.dashscope", name="api-key")} 控制，
 *   会无条件尝试装配 dashscopeChatModel；
 * - 12A 已将 DashScopeChatAutoConfiguration 与 6 个其他 DashScope auto-config 一并排除，
 *   这样 mock 模式不会因 Key 为空启动失败；
 * - 本配置类按 provider=deepseek 手动构造 DashScopeApi + DashScopeChatOptions + DashScopeChatModel + ChatClient，
 *   保证 mock 模式下整个 AI 模型工厂不启动，deepseek 模式下可控装配。
 *
 * 模型名：来自 spring.ai.dashscope.chat.options.model（默认 deepseek-v3），
 * 严禁在本类写死模型名，避免与 yaml 默认值冲突。
 */
@Configuration
@ConditionalOnProperty(prefix = "miaopin.ai", name = "provider",
        havingValue = "deepseek")
public class AiChatClientConfig {

    private static final Logger log = LoggerFactory.getLogger(AiChatClientConfig.class);

    /** 注入 DeepSeekAiService 时用此名称精确获取 ChatClient Bean。 */
    public static final String CHAT_CLIENT_BEAN = "deepseekChatClient";

    @Bean(name = CHAT_CLIENT_BEAN)
    public ChatClient deepseekChatClient(Environment env) {
        String apiKey = env.getProperty("spring.ai.dashscope.api-key");
        if (apiKey == null || apiKey.isBlank()) {
            // 双重保险：12A 的 AiProviderConfig 已校验；这里再校验一次以应对测试场景。
            throw new IllegalStateException(
                    "AI_DASHSCOPE_API_KEY is required when miaopin.ai.provider=deepseek");
        }
        String model = env.getProperty(
                "spring.ai.dashscope.chat.options.model", "deepseek-v3");

        DashScopeApi api = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        DashScopeChatOptions options = DashScopeChatOptions.builder()
                .withModel(model)
                .build();
        DashScopeChatModel chatModel = DashScopeChatModel.builder()
                .dashScopeApi(api)
                .defaultOptions(options)
                .build();
        ChatClient chatClient = ChatClient.builder(chatModel).build();

        log.info("AI provider=deepseek ChatClient wired (model={})", model);
        return chatClient;
    }
}
