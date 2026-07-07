package com.miaopin.modules.job.dto;

import java.math.BigDecimal;

/** 岗位 AI 标签响应。Phase 2B */
public record JobAiTagResp(
        Long id,
        String groupType,
        String tagName,
        String source,
        BigDecimal confidence
) {}
