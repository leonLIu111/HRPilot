package com.miaopin.modules.candidate.dto;

/**
 * 触发 AI 评估响应（Phase 7）。不返回完整报告，详情见 Phase 8 /api/v1/ai/reports/{id}。
 */
public record StartEvaluationResp(
        Long candidateId,
        Long reportId,
        String reportNo,
        String grade,
        String conclusion,
        Integer score,
        String modelVersion
) {}