package com.miaopin.modules.interview.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 面试响应（Phase 9）。字段全部英文 code，前端 i18n 映射。
 */
public record InterviewResponse(
        Long id,
        Long candidateId,
        String candidateName,
        Long jobId,
        String jobName,
        String round,
        LocalDateTime interviewTime,
        String status,
        LocalDate offerJoinDate,
        String entryStatus,
        LocalDate actualJoinDate,
        String interviewer,
        Instant createdAt,
        Instant updatedAt
) {}