package com.miaopin.modules.ai.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Phase 12A: 验证 {@link AiProviderConfig} 启动期校验逻辑。
 *
 * - provider=deepseek 且 api-key 为空 → 抛 IllegalStateException，文案固定；
 * - provider=mock 且 api-key 为空 → 不抛异常；
 * - provider=deepseek 且 api-key 非空 → 不抛异常。
 *
 * 这里直接 new AiProviderConfig(Environment) 单元测，不拉起 Spring 容器；
 * Environment 用 {@link StandardEnvironment} + {@link MapPropertySource} 构造，
 * 避免 SpringApplication / BeanFactory 时序问题。
 */
class AiProviderConfigDeepseekMissingKeyTest {

    @Test
    @DisplayName("provider=deepseek 且 api-key 为空时构造必须 IllegalStateException")
    void deepseek_missing_key_fails_fast() {
        assertThatThrownBy(() -> new AiProviderConfig(env(
                "miaopin.ai.provider", "deepseek",
                "spring.ai.dashscope.api-key", "")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("AI_DASHSCOPE_API_KEY is required when miaopin.ai.provider=deepseek");
    }

    @Test
    @DisplayName("provider=mock 且 api-key 为空时构造不抛异常")
    void mock_does_not_require_api_key() {
        assertThatCode(() -> new AiProviderConfig(env(
                "miaopin.ai.provider", "mock",
                "spring.ai.dashscope.api-key", "")))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("provider=deepseek 且 api-key 有值时构造不抛异常")
    void deepseek_with_key_ok() {
        assertThatCode(() -> new AiProviderConfig(env(
                "miaopin.ai.provider", "deepseek",
                "spring.ai.dashscope.api-key", "sk-test-fake")))
                .doesNotThrowAnyException();
    }

    private static StandardEnvironment env(String... kvs) {
        if (kvs.length % 2 != 0) {
            throw new IllegalArgumentException("kvs must be key/value pairs");
        }
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        for (int i = 0; i < kvs.length; i += 2) {
            map.put(kvs[i], kvs[i + 1]);
        }
        StandardEnvironment env = new StandardEnvironment();
        env.getPropertySources().addFirst(new MapPropertySource("test", Map.copyOf(map)));
        return env;
    }
}
