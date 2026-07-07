package com.miaopin.modules.job.dto;

import java.time.LocalDate;
import java.time.Instant;

/** 岗位列表响应（不含 tags 明细，但含 tagCount 便于表格展示）。Phase 2B + Phase 5 */
public record JobResponse(
        Long id,
        String title,
        String recruitmentType,
        String jobCategory,
        String department,
        Integer headcount,
        Integer salaryMin,
        Integer salaryMax,
        String status,
        Boolean keyPosition,
        String workType,
        String location,
        String priority,
        String recruiter,
        LocalDate startDate,
        Long tagCount,
        Instant createdAt,
        Instant updatedAt
) {}
