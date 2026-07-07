package com.miaopin.modules.interview.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 面试整体更新请求（Phase 9）。所有字段可选，至少传一个。
 */
@Data
public class InterviewUpdateRequest {
    private String round;
    private LocalDateTime interviewTime;
    private String status;
    private String interviewer;
    private LocalDate offerJoinDate;
}