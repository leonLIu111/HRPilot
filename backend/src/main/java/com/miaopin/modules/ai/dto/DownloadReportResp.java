package com.miaopin.modules.ai.dto;

/**
 * 报告下载响应（Phase 8 Mock）。
 * 真实 PDF 生成放后续阶段，本阶段仅返回元信息 + mock URL。
 */
public record DownloadReportResp(
        Long reportId,
        String reportNo,
        String format,           // "pdf"
        Long sizeBytes,
        String url,              // Mock URL
        String generatedAt
) {}
