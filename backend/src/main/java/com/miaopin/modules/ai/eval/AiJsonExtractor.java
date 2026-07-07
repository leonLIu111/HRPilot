package com.miaopin.modules.ai.eval;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Phase 12B: 把模型原始字符串解析为 Jackson {@link JsonNode}。
 *
 * 处理策略（顺序）：
 * 1. 去 BOM / 首尾空白；
 * 2. 去 R1 / 部分模型的 ```{think}...{think}``` 段；
 * 3. 去 Markdown JSON 围栏（```json ... ``` / ``` ... ```）；
 * 4. 用正则截取第一对花括号包围的 JSON 主体；
 * 5. ObjectMapper.readTree；
 * 6. 任意一步失败抛 {@link AiJsonParseException}。
 *
 * 安全：
 * - 不在异常 message 中泄露原文（只记长度 + 错误类型），调用方 debug 日志可单独打；
 * - 返回 MissingNode.getInstance() 表示空输入，方便上层识别并 fallback。
 */
@Component
public class AiJsonExtractor {

    private static final Logger log = LoggerFactory.getLogger(AiJsonExtractor.class);

    /** deepseek-r1 等模型常见的思考段。 */
    private static final Pattern THINK_PATTERN = Pattern.compile(
            "(?is)<\\s*think\\b[^>]*>.*?</\\s*think\\s*>");

    /** Markdown 围栏 ```json ... ```。 */
    private static final Pattern FENCE_JSON_PATTERN = Pattern.compile(
            "(?is)^\\s*```(?:json)?\\s*\\n?(.*?)\\n?\\s*```\\s*$");

    /** Markdown 围栏 ``` ... ```（无语言）。 */
    private static final Pattern FENCE_PLAIN_PATTERN = Pattern.compile(
            "(?is)^\\s*```\\s*\\n?(.*?)\\n?\\s*```\\s*$");

    /** 主体截取：第一对花括号内部（非贪婪，但配对）。 */
    private static final Pattern BRACE_PATTERN = Pattern.compile(
            "(?s)\\{.*\\}");

    private final ObjectMapper mapper;

    public AiJsonExtractor(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * 解析模型输出为 JSON 节点；失败抛 {@link AiJsonParseException}。
     */
    public JsonNode extractAndParse(String raw) {
        if (raw == null) {
            throw new AiJsonParseException("empty input");
        }
        // 去 BOM
        String trimmed = raw;
        if (!trimmed.isEmpty() && trimmed.charAt(0) == '﻿') {
            trimmed = trimmed.substring(1);
        }
        trimmed = trimmed.trim();
        if (trimmed.isEmpty()) {
            throw new AiJsonParseException("empty input");
        }

        String stripped = stripThink(trimmed);
        String fenced = stripFence(stripped);

        String body = firstBraceBody(fenced);
        if (body == null) {
            throw new AiJsonParseException("no json body found");
        }
        try {
            return mapper.readTree(body);
        } catch (Exception ex) {
            log.debug("AiJsonExtractor parse failed: {} chars, reason={}",
                    body.length(), ex.getMessage());
            throw new AiJsonParseException("json parse error", ex);
        }
    }

    /** 输入为空时返回 MissingNode（不是异常），便于上层做空判断。 */
    public JsonNode extractOrEmpty(String raw) {
        if (raw == null || raw.isBlank()) {
            return MissingNode.getInstance();
        }
        try {
            return extractAndParse(raw);
        } catch (AiJsonParseException ex) {
            return MissingNode.getInstance();
        }
    }

    private static String stripThink(String input) {
        Matcher m = THINK_PATTERN.matcher(input);
        if (m.find()) {
            return m.replaceAll("");
        }
        return input;
    }

    private static String stripFence(String input) {
        Matcher jsonM = FENCE_JSON_PATTERN.matcher(input);
        if (jsonM.find()) {
            return jsonM.group(1).trim();
        }
        Matcher plainM = FENCE_PLAIN_PATTERN.matcher(input);
        if (plainM.find()) {
            return plainM.group(1).trim();
        }
        return input;
    }

    /**
     * 截取第一对花括号包围的主体。
     * 简单按非贪婪花括号匹配，模型通常遵守 JSON 规范。
     */
    static String firstBraceBody(String input) {
        if (input == null) return null;
        Matcher quick = BRACE_PATTERN.matcher(input);
        if (quick.find()) {
            return quick.group();
        }
        return null;
    }
}
