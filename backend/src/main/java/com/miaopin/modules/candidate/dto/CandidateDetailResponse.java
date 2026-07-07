package com.miaopin.modules.candidate.dto;

import java.time.Instant;

/** 候选人详情响应。Phase 2C */
public record CandidateDetailResponse(
        Long id,
        String name,
        String contact,
        String source,
        Long targetJobId,
        String appliedJobName,
        Long latestResumeId,
        Integer resumeVersion,
        String status,
        String poolStatus,
        String evaluationGrade,
        Instant createdAt,
        Instant updatedAt
) {}
