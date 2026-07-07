package com.miaopin.modules.ai.dto;

import java.util.List;

public record FillFormResp(
        String suggestedTitle,
        String jobCategory,        // JobCategoryEnum code
        String recruitmentType,   // RecruitTypeEnum code
        String defaultStatus,     // JobStatusEnum code
        String department,
        Integer headcount,
        Integer salaryMin,
        Integer salaryMax,
        String jobDescription,
        String jobRequirement,
        List<AiTagResp> tags
) {}
