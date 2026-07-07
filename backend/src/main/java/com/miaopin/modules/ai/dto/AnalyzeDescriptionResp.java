package com.miaopin.modules.ai.dto;

import java.math.BigDecimal;
import java.util.List;

public record AnalyzeDescriptionResp(
        String suggestedTitle,
        String jobCategory,         // JobCategoryEnum code
        String recruitmentType,    // RecruitTypeEnum code
        String defaultStatus,      // JobStatusEnum code
        BigDecimal confidence,
        List<AiTagResp> tags
) {}
