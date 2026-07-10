package com.miaopin.modules.ai.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.AiReportStatusEnum;
import com.miaopin.common.enums.RiskLevelEnum;
import com.miaopin.modules.ai.config.AiChatClientConfig;
import com.miaopin.modules.ai.config.AiProperties;
import com.miaopin.modules.ai.eval.AiContentFilter;
import com.miaopin.modules.ai.eval.AiContentFilter.FilterDecision;
import com.miaopin.modules.ai.eval.AiJsonExtractor;
import com.miaopin.modules.ai.eval.AiJsonParseException;
import com.miaopin.modules.ai.eval.EvaluationRequest;
import com.miaopin.modules.ai.eval.EvaluationResult;
import com.miaopin.modules.ai.prompt.AiPromptTemplate;
import com.miaopin.modules.ai.service.AiEvaluationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Phase 12C: DeepSeek Provider 候选人评估真实实现。
 *
 * 行为：
 * - 调用前构造评估 prompt（{@link AiPromptTemplate#buildCandidateEvaluationPrompt}）；
 * - 解析 + 过滤（用 hardVerdict=true 的 ContentFilter，禁止"必须录用/淘汰"等绝对结论）；
 * - 失败 / Filter 命中 → fallback 到 MockEvaluationService 并标注 aiGenerated=true、fallbackUsed=true；
 *   fallback-to-mock=false 时抛 BizException；
 *   失败时 needsHumanReview 始终为 true，aiErrorSummary 留摘要。
 *
 * 不做的事：
 * - 不写 entity 不写库（写库是 CandidateServiceImpl 的职责）；
 * - 不臆造简历；
 * - 不基于敏感属性评价；
 * - 不输出绝对录用 / 淘汰结论（由 ContentFilter 强制拦截）。
 */
@Service
@ConditionalOnProperty(prefix = "miaopin.ai", name = "provider",
        havingValue = "deepseek")
public class DeepSeekEvaluationService implements AiEvaluationService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekEvaluationService.class);

    private final ChatClient chatClient;
    private final AiJsonExtractor jsonExtractor;
    /** 评估场景专用过滤器：硬性结论规则启用。 */
    private final AiContentFilter contentFilter;
    private final AiProperties props;

    public DeepSeekEvaluationService(
            @Qualifier(AiChatClientConfig.CHAT_CLIENT_BEAN) ChatClient chatClient,
            AiJsonExtractor jsonExtractor,
            AiProperties props) {
        this.chatClient = chatClient;
        this.jsonExtractor = jsonExtractor;
        // 评估场景必启用硬性结论规则，不得输出"必须录用/淘汰"。
        this.contentFilter = new AiContentFilter(true);
        this.props = props;
    }

    @Override
    public EvaluationResult evaluate(EvaluationRequest request) {
        if (request == null || request.candidateId() == null || request.jobId() == null) {
            throw new IllegalArgumentException("candidateId / jobId 不能为空");
        }
        String userPrompt = AiPromptTemplate.buildCandidateEvaluationPrompt(request);

        String raw;
        try {
            raw = callChat(userPrompt);
        } catch (RuntimeException ex) {
            log.warn("DeepSeek evaluation call failed: {}", summary(ex, null));
            return fallbackWrap(request, ex, null);
        }

        JsonNode root;
        try {
            root = jsonExtractor.extractAndParse(raw);
        } catch (AiJsonParseException ex) {
            log.warn("DeepSeek evaluation parse failed: {}", summary(ex, null));
            return fallbackWrap(request, ex, null);
        }

        FilterDecision decision = contentFilter.auditJson(root);
        if (decision.blocked()) {
            log.warn("DeepSeek evaluation filter hit: {}", summary(null, decision));
            return fallbackWrap(request, null, decision);
        }

        return mapSuccess(request, root);
    }

    /* ---------------- helpers ---------------- */

    private String callChat(String userPrompt) {
        long start = System.currentTimeMillis();
        try {
            String content = chatClient.prompt()
                    .system(AiPromptTemplate.SYSTEM_RULES)
                    .user(userPrompt)
                    .call()
                    .content();
            long ms = System.currentTimeMillis() - start;
            log.debug("DeepSeek evaluation rawLen={}", content == null ? 0 : content.length());
            log.info("provider=deepseek evaluation latency={}ms", ms);
            return content;
        } catch (RuntimeException ex) {
            long ms = System.currentTimeMillis() - start;
            log.warn("provider=deepseek evaluation call failed latency={}ms cause={}:{}",
                    ms, ex.getClass().getSimpleName(),
                    ex.getMessage() == null ? "" : ex.getMessage());
            throw ex;
        }
    }

    private EvaluationResult fallbackWrap(EvaluationRequest req,
                                          Throwable throwable,
                                          FilterDecision decision) {
        if (!props.isFallbackToMock()) {
            throw new com.miaopin.common.exception.BizException(
                    com.miaopin.common.exception.ErrorCode.BIZ_ERROR,
                    "AI 服务暂不可用，请稍后重试：" + summary(throwable, decision));
        }
        EvaluationResult mock = new MockEvaluationService().evaluate(req);
        String err = summary(throwable, decision);
        return EvaluationResult.of(
                mock.grade(), mock.score(), mock.conclusion(),
                mock.matchRate(), mock.resumeCredibility(), mock.riskLevel(),
                mock.radar(), mock.analysisJson(),
                AiReportStatusEnum.SUCCESS, mock.modelVersion(),
                props.normalizedProvider(),
                props.normalizedProvider() + ":mock-fallback",
                /* aiGenerated */ true,
                /* fallbackUsed */ true,
                /* needsHumanReview */ true,
                err);
    }

    private EvaluationResult mapSuccess(EvaluationRequest req, JsonNode root) {
        AiGradeEnum grade = parseGrade(textOr(root.get("grade"), "B"));
        AiConclusionEnum conclusion = parseConclusion(
                textOr(root.get("recommendation"), "CAUTIOUS_RECOMMEND"));
        Integer score = intOr(root.get("overallScore"), 60);
        RiskLevelEnum risk = mapRiskFromScore(score == null ? 60 : score);
        Integer matchRate = intOr(safeNode(root, "competencyScores", "experienceMatch"), 60);
        Integer resumeCredibility = intOr(safeNode(root, "competencyScores", "skillMatch"), 60);
        Map<String, Integer> radar = parseRadar(root.get("radar"));

        StringBuilder analysisJson = new StringBuilder("{");
        analysisJson.append("\"summary\":").append(jsonString(textOr(root.get("matchSummary"), ""))).append(',');
        analysisJson.append("\"advantages\":").append(jsonArray(textList(root.get("advantages")))).append(',');
        analysisJson.append("\"risks\":").append(jsonArray(textList(root.get("risks")))).append(',');
        analysisJson.append("\"interviewSuggestions\":").append(jsonArray(textList(root.get("interviewSuggestions"))));
        analysisJson.append('}');

        boolean needsHuman = booleanOr(root.get("needsHumanReview"), true);

        return EvaluationResult.of(
                grade, score, conclusion, matchRate, resumeCredibility, risk,
                radar, analysisJson.toString(),
                AiReportStatusEnum.SUCCESS, "deepseek-v1",
                "deepseek",
                textOr(root.get("model"), "deepseek"),
                /* aiGenerated */ true,
                /* fallbackUsed */ false,
                /* needsHumanReview */ needsHuman,
                /* aiErrorSummary */ null);
    }

    private static JsonNode safeNode(JsonNode root, String... keys) {
        if (root == null || keys == null) return null;
        JsonNode cur = root;
        for (String k : keys) {
            if (cur == null) return null;
            cur = cur.get(k);
        }
        return cur;
    }

    private static String textOr(JsonNode n, String fallback) {
        return n == null || n.isNull() || !n.isTextual() ? fallback : n.asText();
    }

    private static Integer intOr(JsonNode n, Integer fallback) {
        if (n == null || n.isNull()) return fallback;
        if (n.isNumber()) return n.intValue();
        if (n.isTextual()) {
            try { return Integer.parseInt(n.asText()); } catch (NumberFormatException ex) { return fallback; }
        }
        return fallback;
    }

    private static Boolean booleanOr(JsonNode n, Boolean fallback) {
        if (n == null || n.isNull()) return fallback;
        if (n.isBoolean()) return n.booleanValue();
        if (n.isTextual()) return Boolean.parseBoolean(n.asText());
        return fallback;
    }

    private static List<String> textList(JsonNode n) {
        if (n == null || !n.isArray()) return List.of();
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        for (int i = 0; i < n.size(); i++) {
            JsonNode x = n.get(i);
            if (x != null && x.isTextual()) out.add(x.asText());
        }
        return out;
    }

    private static Map<String, Integer> parseRadar(JsonNode n) {
        Map<String, Integer> radar = new LinkedHashMap<>();
        if (n == null || !n.isObject()) return radar;
        var it = n.fields();
        while (it.hasNext()) {
            var e = it.next();
            radar.put(e.getKey(), intOr(e.getValue(), 0));
        }
        return radar;
    }

    private static AiGradeEnum parseGrade(String s) {
        for (AiGradeEnum e : AiGradeEnum.values()) {
            if (e.name().equalsIgnoreCase(s) || e.getCode().equalsIgnoreCase(s)) return e;
        }
        return AiGradeEnum.B;
    }

    private static AiConclusionEnum parseConclusion(String s) {
        for (AiConclusionEnum e : AiConclusionEnum.values()) {
            if (e.name().equalsIgnoreCase(s) || e.getCode().equalsIgnoreCase(s)) return e;
        }
        return AiConclusionEnum.CAUTIOUS_RECOMMEND;
    }

    private static RiskLevelEnum mapRiskFromScore(int score) {
        if (score >= 85) return RiskLevelEnum.LOW;
        if (score >= 70) return RiskLevelEnum.LOW_MID;
        if (score >= 55) return RiskLevelEnum.MID;
        if (score >= 40) return RiskLevelEnum.MID_HIGH;
        return RiskLevelEnum.HIGH;
    }

    private static String jsonString(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private static String jsonArray(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(jsonString(list.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static String summary(Throwable throwable, FilterDecision decision) {
        if (decision != null && decision.blocked()) {
            return decision.reason() == null ? "filter" : decision.reason();
        }
        if (throwable == null) return "unknown";
        String name = throwable.getClass().getSimpleName();
        String msg = throwable.getMessage();
        if (msg == null || msg.isBlank()) return name;
        return msg.length() > 100 ? name + ":" + msg.substring(0, 100) : name + ":" + msg;
    }
}
