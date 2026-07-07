package com.miaopin.modules.interview.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

/**
 * 入职状态 PATCH 请求（Phase 9）。
 * entryStatus 必填；actualJoinDate 与 offerJoinDate 可选。
 */
@Data
public class InterviewOnboardingPatchRequest {
    @NotBlank(message = "entryStatus 必填")
    private String entryStatus;

    private LocalDate offerJoinDate;

    private LocalDate actualJoinDate;
}