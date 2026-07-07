package com.miaopin.modules.ai.eval;

/**
 * Phase 12B: AI 模型输出 JSON 解析失败异常。
 *
 * 用于把 {@link AiJsonExtractor} 内部解析异常统一抽象，
 * 上层（{@link com.miaopin.modules.ai.service.impl.DeepSeekAiService} /
 * {@link AiFallbackHandler}）按类型决定是否降级 Mock。
 *
 * 不暴露模型原始内容（避免栈 / 日志泄漏简历数据）。
 */
public class AiJsonParseException extends RuntimeException {

    public AiJsonParseException(String message) {
        super(message);
    }

    public AiJsonParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
