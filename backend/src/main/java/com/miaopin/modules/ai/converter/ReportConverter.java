package com.miaopin.modules.ai.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.miaopin.common.entity.BaseEntity;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.ai.dto.AiReportResp;
import com.miaopin.modules.ai_evaluation_report.entity.AiEvaluationReportEntity;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.job.entity.JobEntity;

import java.util.List;
import java.util.Map;

/**
 * AI 评估报告 Entity ↔ Resp 转换（Phase 8）。
 *
 * 设计要点：
 * - 雷达 / 分析 JSON 在入库前已被 Service 层序列化为字符串；
 *   此处只做反序列化，不参与业务逻辑。
 * - 候选人姓名 / 岗位名称做冗余读取，避免前端二次请求。
 * - reportNo / grade / conclusion / riskLevel 走英文 code，前端用 enums 映射。
 */
public final class ReportConverter {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Integer>> RADAR_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<AiReportResp.ReportItem>> ITEM_TYPE = new TypeReference<>() {};

    private ReportConverter() {}

    public static AiReportResp toResp(AiEvaluationReportEntity e,
                                       CandidateEntity candidate,
                                       JobEntity job) {
        if (e == null) return null;
        return new AiReportResp(
                e.getId(),
                e.getReportNo(),
                formatInstant(e),
                candidate != null ? candidate.getId() : e.getCandidateId(),
                candidate != null ? candidate.getName() : null,
                job != null ? job.getId() : e.getJobId(),
                job != null ? job.getName() : (candidate != null ? candidate.getAppliedJobName() : null),
                e.getScore(),
                e.getGrade().getCode(),
                e.getConclusion().getCode(),
                e.getMatchRate(),
                e.getResumeCredibility(),
                e.getRiskLevel().getCode(),
                parseRadar(e.getRadarJson()),
                parseItems(e.getAnalysisJson(), "strengths"),
                parseItems(e.getAnalysisJson(), "risks"),
                parseTips(e.getAnalysisJson()),
                e.getStatus().getCode(),
                e.getModelVersion(),
                com.miaopin.modules.ai.util.AiDisclaimer.TEXT,
                /* ====== Phase 12C ====== */
                e.getAiProvider(),
                e.getAiModel(),
                e.isAiGenerated(),
                e.isFallbackUsed(),
                e.isNeedsHumanReview(),
                e.getAiErrorSummary()
        );
    }

    private static String formatInstant(AiEvaluationReportEntity e) {
        if (e != null && e.getCreatedAt() != null) {
            return e.getCreatedAt().toString();
        }
        return null;
    }

    private static Map<String, Integer> parseRadar(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return MAPPER.readValue(json, RADAR_TYPE);
        } catch (JsonProcessingException ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR,
                    "报告雷达数据解析失败: " + ex.getOriginalMessage());
        }
    }

    /**
     * analysisJson 兼容两种 schema：
     * - 新结构（Phase 8）：{"strengths":[...], "risks":[...], "tips":[...]}
     * - 旧结构（Phase 7 兼容）：[{"title":"...","detail":"..."}]
     *
     * 按 key 区分读取；旧结构下 strengths/risks/tips 皆从该数组推导。
     */
    private static List<AiReportResp.ReportItem> parseItems(String json, String key) {
        if (json == null || json.isBlank()) return List.of();
        try {
            Map<String, Object> root = MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
            Object node = root.get(key);
            if (node instanceof List<?> list) {
                return MAPPER.convertValue(list, ITEM_TYPE);
            }
            if (root instanceof List<?> direct) {
                return MAPPER.convertValue(direct, ITEM_TYPE);
            }
            return List.of();
        } catch (JsonProcessingException ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR,
                    "报告分析数据解析失败: " + ex.getOriginalMessage());
        }
    }

    private static List<String> parseTips(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            Map<String, Object> root = MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
            Object node = root.get("tips");
            if (node instanceof List<?> list) {
                return list.stream().map(String::valueOf).toList();
            }
            return List.of();
        } catch (JsonProcessingException ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR,
                    "报告面试建议解析失败: " + ex.getOriginalMessage());
        }
    }
}