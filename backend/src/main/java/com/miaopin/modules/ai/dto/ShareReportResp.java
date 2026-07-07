package com.miaopin.modules.ai.dto;

/**
 * 报告分享响应（Phase 8 Mock）。短 token + 过期时间。
 */
public record ShareReportResp(
        Long reportId,
        String shareToken,
        String shareUrl,
        String expireAt           // ISO instant
) {}
