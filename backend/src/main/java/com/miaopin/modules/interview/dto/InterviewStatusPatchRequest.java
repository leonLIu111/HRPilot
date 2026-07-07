package com.miaopin.modules.interview.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 面试状态 PATCH 请求（Phase 9）。
 */
@Data
public class InterviewStatusPatchRequest {
    @NotBlank(message = "status 必填")
    private String status;
}