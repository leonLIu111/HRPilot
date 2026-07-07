package com.miaopin.modules.candidate.controller;

import com.miaopin.common.api.R;
import com.miaopin.modules.ai.dto.AiReportResp;
import com.miaopin.modules.ai.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 候选人维度查询最新 AI 评估报告（Phase 8）。前缀 /api/v1/candidates
 *
 * - GET /api/v1/candidates/{candidateId}/evaluation-report
 *   从候选人入口直接拿最新一份报告，避免前端先去 /ai/reports/list 再筛。
 */
@Tag(name = "Candidate · Evaluation", description = "候选人评估报告查询")
@RestController
@RequestMapping("/api/v1/candidates")
@RequiredArgsConstructor
public class EvaluationReportLookupController {

    private final ReportService reportService;

    @Operation(summary = "取该候选人最新一份 AI 评估报告")
    @GetMapping("/{candidateId}/evaluation-report")
    public R<AiReportResp> getLatestReport(@PathVariable Long candidateId) {
        return R.ok("latest report fetched", reportService.getLatestByCandidate(candidateId));
    }
}