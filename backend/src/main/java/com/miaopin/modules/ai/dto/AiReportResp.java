package com.miaopin.modules.ai.dto;

import java.util.List;
import java.util.Map;

/**
 * AI 评估报告完整响应（Phase 8 + Phase 12C 元信息）。
 *
 * 12C 新增字段（aiGenerated / fallbackUsed / needsHumanReview / aiErrorSummary）
 * 由 ReportConverter 从 entity 对应字段映射，旧数据（12C 之前）这些字段为默认，
 * 前端暂未直接消费，但已暴露在 DTO，后续可以直接渲染。
 *
 * strengths / risks / interviewTips 由服务按 grade + risk + radar 派生（非歧视性）。
 */
public record AiReportResp(
        Long id,
        String reportNo,
        String generatedAt,                  // ISO instant
        Long candidateId,
        String candidateName,
        Long jobId,
        String appliedJobName,
        Integer score,                       // 综合评分 0-100
        String grade,                         // A/B/C/D
        String conclusion,                    // STRONGLY_RECOMMEND ...
        Integer matchRate,                   // 岗位匹配度 0-100
        Integer resumeCredibility,            // 简历完整度 0-100
        String riskLevel,                     // LOW / LOW_MID / MID / MID_HIGH / HIGH
        Map<String, Integer> radar,           // 6 维雷达
        List<ReportItem> strengths,            // 匹配优势
        List<ReportItem> risks,                // 风险提示
        List<String> interviewTips,            // 面试建议
        String status,                         // SUCCESS / FAILED
        String modelVersion,
        String disclaimer,                      // AI 辅助判断免责声明

        /* ====== Phase 12C ====== */
        String aiProvider,                    // mock / deepseek / ...
        String aiModel,                       // deepseek-v3 / mock-v1 / ...
        Boolean aiGenerated,                  // 本次评估是否由真实大模型生成
        Boolean fallbackUsed,                 // 本次评估是否降级到 Mock
        Boolean needsHumanReview,             // 是否需要人工二次确认
        String aiErrorSummary                 // 错误摘要（最多 255 字符）
) {
    public record ReportItem(String title, String detail) {}
}
