package com.miaopin.modules.ai.controller;

import com.miaopin.common.api.R;
import com.miaopin.modules.ai.dto.AiReportResp;
import com.miaopin.modules.ai.dto.DownloadReportResp;
import com.miaopin.modules.ai.dto.ShareReportResp;
import com.miaopin.modules.ai.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * AI 评估报告 API（Phase 8）。前缀 /api/v1/ai/reports
 *
 * 端点：
 * - GET  /api/v1/ai/reports/{id}
 * - POST /api/v1/ai/reports/{id}/download  （Mock PDF 元信息）
 * - POST /api/v1/ai/reports/{id}/share     （Mock 短 token）
 *
 * 候选人维度的报告查询由 {@link com.miaopin.modules.candidate.controller.EvaluationReportLookupController} 承载。
 */
@Tag(name = "AI · Report", description = "AI 评估报告查询 / 下载 / 分享（Mock）")
@RestController
@RequestMapping("/api/v1/ai/reports")
@RequiredArgsConstructor
public class AiReportController {

    private final ReportService reportService;

    @Operation(summary = "查询 AI 评估报告详情")
    @GetMapping("/{id}")
    public R<AiReportResp> getReport(@PathVariable Long id) {
        return R.ok("report fetched", reportService.getReport(id));
    }

    @Operation(summary = "下载报告（Mock，返回 PDF 元信息）")
    @PostMapping("/{id}/download")
    public R<DownloadReportResp> download(@PathVariable Long id) {
        return R.ok("download prepared", reportService.download(id));
    }

    @Operation(summary = "生成分享短链（Mock）")
    @PostMapping("/{id}/share")
    public R<ShareReportResp> share(@PathVariable Long id,
                                    @RequestBody(required = false) Map<String, Object> body) {
        Integer ttl = null;
        if (body != null && body.get("ttlHours") instanceof Number n) {
            ttl = n.intValue();
        }
        return R.ok("share token issued", reportService.share(id, ttl));
    }
}