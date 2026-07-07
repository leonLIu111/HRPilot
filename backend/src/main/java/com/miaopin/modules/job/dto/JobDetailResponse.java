package com.miaopin.modules.job.dto;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

/** 岗位详情响应（含 tags）。Phase 2B */
public record JobDetailResponse(
        Long id,
        String title,
        String recruitmentType,
        String jobCategory,
        String department,
        Integer headcount,
        Integer salaryMin,
        Integer salaryMax,
        String jobDescription,
        String jobRequirement,
        String status,
        Boolean keyPosition,
        String workType,
        String location,
        String priority,
        String recruiter,
        LocalDate startDate,
        Instant createdAt,
        Instant updatedAt,
        List<JobAiTagResp> tags
) {}
