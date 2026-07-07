package com.miaopin.modules.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Phase 12A: AI Provider 配置（绑定 miaopin.ai.*）。
 *
 * 字段：
 * - provider：mock（默认 / 无 Key）| deepseek（启动期校验 API Key）
 * - fallbackToMock：运行期调用失败 / 超时 / 解析错是否降级 Mock。
 *   注意：仅运行期生效；不会反向让 deepseek 在启动期静默走 mock。
 * - timeoutSeconds：单次 LLM 调用超时（秒），仅 deepseek 生效。
 *
 * 模型名（deepseek-v3 / deepseek-r1 / ...）来自 spring.ai.dashscope.chat.options.model，
 * 由环境变量 MIAOPIN_AI_DEEPSEEK_MODEL 控制；本类不持有模型名以避免与 yaml 重复声明。
 */
@ConfigurationProperties(prefix = "miaopin.ai")
public class AiProperties {

    /** mock（默认） | deepseek */
    private String provider = "mock";

    /** 运行期调用错时是否降级 Mock。 */
    private boolean fallbackToMock = true;

    /** 单次 LLM 调用超时（秒），仅 deepseek 生效。 */
    private int timeoutSeconds = 30;

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public boolean isFallbackToMock() {
        return fallbackToMock;
    }

    public void setFallbackToMock(boolean fallbackToMock) {
        this.fallbackToMock = fallbackToMock;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    /** 归一化 provider 名（trim + lowercase），避免环境变量带空格 / 大小写导致 Bean 互斥失效。 */
    public String normalizedProvider() {
        return provider == null ? "mock" : provider.trim().toLowerCase();
    }

    /** 是否为 mock 模式（归一化后）。 */
    public boolean isMock() {
        return !"deepseek".equals(normalizedProvider());
    }
}
