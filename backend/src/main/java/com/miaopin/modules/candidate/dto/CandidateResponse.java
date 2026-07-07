package com.miaopin.modules.candidate.dto;

import java.time.Instant;

/** 候选人列表响应。Phase 2C */
public record CandidateResponse(
        Long id,
        String name,
        String contact,
        String source,
        Long targetJobId,
        String appliedJobName,
        String status,
        String poolStatus,
        String evaluationGrade,
        Integer resumeVersion,
        Instant createdAt,
        Instant updatedAt
) {}
