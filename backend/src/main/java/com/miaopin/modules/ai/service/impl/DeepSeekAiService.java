package com.miaopin.modules.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.miaopin.common.enums.JobCategoryEnum;
import com.miaopin.common.enums.RecruitTypeEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.ai.config.AiChatClientConfig;
import com.miaopin.modules.ai.dto.AiTagResp;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;
import com.miaopin.modules.ai.eval.AiContentFilter;
import com.miaopin.modules.ai.eval.AiContentFilter.FilterDecision;
import com.miaopin.modules.ai.eval.AiFallbackHandler;
import com.miaopin.modules.ai.eval.AiJsonExtractor;
import com.miaopin.modules.ai.eval.AiJsonParseException;
import com.miaopin.modules.ai.prompt.AiPromptTemplate;
import com.miaopin.modules.ai.service.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Phase 12B: DeepSeek Provider 真实实现。
 *
 * 行为：
 * - 注入 {@link ChatClient}（来自 {@link AiChatClientConfig}）；
 * - 调用前构造 user prompt（{@link AiPromptTemplate}）；
 * - 拿到原始字符串后用 {@link AiJsonExtractor} 提取 JSON；
 * - 通过 {@link AiContentFilter} 审计敏感招聘条件 / 超长 / 空输出；
 * - 失败 / 解析错 / Filter 命中 → 走 {@link AiFallbackHandler}（默认 fallback-to-mock=true）。
 *
 * 不做的事：
 * - 不接入候选人评估；留给 Phase 12C 通过 {@code AiEvaluationService} 单独实现；
 * - 不写 Entity / schema；
 * - 不修改前端 DTO 字段。
 *
 * 边界（v1.1）：
 * - 模型名 / key 全部走 Spring Environment，不写死；
 * - 日志：debug 仅记"原始字符串长度 + 错误类型"，info 记 provider/model/latency，
 *   warn 记 fallback 触发；
 * - 不打印完整简历 / 完整 prompt（业务 Service 也不直接拼接 prompt，详见 AiPromptTemplate）。
 */
@Service
@ConditionalOnProperty(prefix = "miaopin.ai", name = "provider",
        havingValue = "deepseek")
public class DeepSeekAiService implements AiService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekAiService.class);

    private final ChatClient chatClient;
    private final AiJsonExtractor jsonExtractor;
    private final AiContentFilter contentFilter;
    private final AiFallbackHandler fallbackHandler;

    public DeepSeekAiService(
            @org.springframework.beans.factory.annotation.Qualifier(AiChatClientConfig.CHAT_CLIENT_BEAN)
                    ChatClient chatClient,
            AiJsonExtractor jsonExtractor,
            AiContentFilter contentFilter,
            AiFallbackHandler fallbackHandler) {
        this.chatClient = chatClient;
        this.jsonExtractor = jsonExtractor;
        this.contentFilter = contentFilter;
        this.fallbackHandler = fallbackHandler;
    }

    @Override
    public AnalyzeDescriptionResp analyzeDescription(AnalyzeDescriptionReq request) {
        if (request == null || request.getRequirementText() == null
                || request.getRequirementText().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "requirementText 不能为空");
        }
        String userPrompt;
        try {
            userPrompt = AiPromptTemplate.buildAnalyzeJobPrompt(request);
        } catch (IllegalArgumentException ex) {
            throw new BizException(ErrorCode.BAD_REQUEST, ex.getMessage());
        }

        String raw;
        try {
            raw = callChat("analyze-description", userPrompt);
        } catch (RuntimeException ex) {
            // 实时 LLM 调用（网络 / SDK / 超时等）失败 → 走 fallback
            return fallbackHandler.handleAnalyzeFailure(request, ex, null);
        }
        JsonNode root;
        try {
            root = jsonExtractor.extractAndParse(raw);
        } catch (AiJsonParseException ex) {
            return fallbackHandler.handleAnalyzeFailure(request, ex, null);
        }
        FilterDecision decision = contentFilter.auditJson(root);
        if (decision.blocked()) {
            return fallbackHandler.handleAnalyzeFailure(request, null, decision);
        }
        return mapAnalyze(root);
    }

    @Override
    public FillFormResp fillForm(FillFormReq request) {
        if (request == null || request.getRequirementText() == null
                || request.getRequirementText().isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "requirementText 不能为空");
        }
        String userPrompt;
        try {
            userPrompt = AiPromptTemplate.buildFillJobFormPrompt(request);
        } catch (IllegalArgumentException ex) {
            throw new BizException(ErrorCode.BAD_REQUEST, ex.getMessage());
        }

        String raw;
        try {
            raw = callChat("fill-form", userPrompt);
        } catch (RuntimeException ex) {
            // 实时 LLM 调用失败 → 走 fallback
            return fallbackHandler.handleFillFormFailure(request, ex, null);
        }
        JsonNode root;
        try {
            root = jsonExtractor.extractAndParse(raw);
        } catch (AiJsonParseException ex) {
            return fallbackHandler.handleFillFormFailure(request, ex, null);
        }
        FilterDecision decision = contentFilter.auditJson(root);
        if (decision.blocked()) {
            return fallbackHandler.handleFillFormFailure(request, null, decision);
        }
        return mapFillForm(request, root);
    }

    /* ---------------- helpers ---------------- */

    private String callChat(String tag, String userPrompt) {
        long start = System.currentTimeMillis();
        try {
            String content = chatClient.prompt()
                    .system(AiPromptTemplate.SYSTEM_RULES)
                    .user(userPrompt)
                    .call()
                    .content();
            long ms = System.currentTimeMillis() - start;
            if (log.isDebugEnabled()) {
                log.debug("[{}] model=DeepSeek rawLen={}", tag,
                        content == null ? 0 : content.length());
            }
            log.info("[{}] provider=deepseek latency={}ms", tag, ms);
            return content;
        } catch (RuntimeException ex) {
            long ms = System.currentTimeMillis() - start;
            log.warn("[{}] provider=deepseek call failed latency={}ms cause={}:{}",
                    tag, ms, ex.getClass().getSimpleName(),
                    ex.getMessage() == null ? "" : ex.getMessage());
            throw ex;
        }
    }

    private static AnalyzeDescriptionResp mapAnalyze(JsonNode root) {
        String title = textOr(root.get("jobTitle"), "通用岗位");
        String category = normalizeCategory(textOr(root.get("jobCategory"), "OTHER"));
        String recruitType = normalizeRecruitType(textOr(root.get("recruitmentType"),
                "SOCIAL_RECRUITMENT"));
        String status = textOr(root.get("defaultStatus"), "DRAFT");
        BigDecimal confidence = decimalOr(root.get("confidence"), new BigDecimal("0.70"));
        List<AiTagResp> tags = parseTags(root.get("tags"));
        return new AnalyzeDescriptionResp(title, category, recruitType, status, confidence, tags);
    }

    private FillFormResp mapFillForm(FillFormReq req, JsonNode root) {
        String title = textOr(root.get("jobTitle"), "通用岗位");
        String category = normalizeCategory(textOr(root.get("jobCategory"), "OTHER"));
        String recruitType = normalizeRecruitType(textOr(root.get("recruitmentType"),
                "SOCIAL_RECRUITMENT"));
        String department = textOr(root.get("department"), "人力资源部");
        Integer salaryMin = intOr(root.get("salaryMin"), 20);
        Integer salaryMax = intOr(root.get("salaryMax"), 40);
        List<String> responsibilities = stringListOr(root.get("responsibilities"));
        List<String> requirements = stringListOr(root.get("requirements"));
        List<AiTagResp> aiTags = parseTags(root.get("tags"));
        List<AiTagResp> selected = req == null || req.getSelectedTags() == null
                ? List.of() : req.getSelectedTags();
        List<AiTagResp> tags = !aiTags.isEmpty() ? aiTags : selected;

        return new FillFormResp(title, category, recruitType, "DRAFT", department,
                1, salaryMin, salaryMax, joinLines(responsibilities),
                joinLines(requirements), tags);
    }

    private static List<AiTagResp> parseTags(JsonNode node) {
        if (node == null || !node.isArray()) return List.of();
        List<AiTagResp> out = new ArrayList<>();
        for (int i = 0; i < node.size(); i++) {
            JsonNode n = node.get(i);
            if (n == null || !n.isObject()) continue;
            String type = textOr(n.get("type"), "GENERAL");
            String name = textOr(n.get("name"), "");
            BigDecimal confidence = decimalOr(n.get("confidence"), new BigDecimal("0.70"));
            if (!name.isBlank()) {
                out.add(new AiTagResp(type, name, confidence));
            }
        }
        return out;
    }

    private static String textOr(JsonNode node, String fallback) {
        return node == null || node.isNull() || !node.isTextual() ? fallback : node.asText();
    }

    private static BigDecimal decimalOr(JsonNode node, BigDecimal fallback) {
        if (node == null || node.isNull()) return fallback;
        if (node.isNumber()) return new BigDecimal(node.asText());
        if (node.isTextual()) {
            try {
                return new BigDecimal(node.asText());
            } catch (NumberFormatException ex) {
                return fallback;
            }
        }
        return fallback;
    }

    private static Integer intOr(JsonNode node, Integer fallback) {
        if (node == null || node.isNull()) return fallback;
        if (node.isNumber()) return node.intValue();
        if (node.isTextual()) {
            try {
                return Integer.parseInt(node.asText());
            } catch (NumberFormatException ex) {
                return fallback;
            }
        }
        return fallback;
    }

    private static List<String> stringListOr(JsonNode node) {
        if (node == null || !node.isArray()) return List.of();
        List<String> out = new ArrayList<>();
        for (int i = 0; i < node.size(); i++) {
            JsonNode n = node.get(i);
            if (n != null && n.isTextual()) out.add(n.asText());
        }
        return out;
    }

    private static String joinLines(List<String> lines) {
        if (lines == null || lines.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(i + 1).append(". ").append(lines.get(i));
        }
        return sb.toString();
    }

    private static String normalizeCategory(String raw) {
        for (JobCategoryEnum e : JobCategoryEnum.values()) {
            if (e.name().equalsIgnoreCase(raw) || e.getCode().equalsIgnoreCase(raw)) {
                return e.getCode();
            }
        }
        return "OTHER";
    }

    private static String normalizeRecruitType(String raw) {
        for (RecruitTypeEnum e : RecruitTypeEnum.values()) {
            if (e.name().equalsIgnoreCase(raw) || e.getCode().equalsIgnoreCase(raw)) {
                return e.getCode();
            }
        }
        return "SOCIAL_RECRUITMENT";
    }
}
