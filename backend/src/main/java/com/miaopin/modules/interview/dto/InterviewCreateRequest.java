package com.miaopin.modules.interview.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 面试创建请求（Phase 9）。
 * 必填：candidateId / jobId / round / interviewTime；
 * 可选：status（默认 TO_SCHEDULE）/ interviewer / offerJoinDate。
 */
@Data
public class InterviewCreateRequest {

    @NotNull(message = "candidateId 必填")
    private Long candidateId;

    @NotNull(message = "jobId 必填")
    private Long jobId;

    @NotNull(message = "round 必填")
    private String round;

    @NotNull(message = "interviewTime 必填")
    private LocalDateTime interviewTime;

    /** 可选，默认 TO_SCHEDULE */
    private String status;

    private String interviewer;

    private LocalDate offerJoinDate;
}