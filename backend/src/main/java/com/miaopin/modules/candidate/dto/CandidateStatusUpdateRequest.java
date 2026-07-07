package com.miaopin.modules.candidate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 候选人状态修改请求（interviewStatus 主状态）。Phase 2C */
@Data
@Schema(description = "候选人状态修改请求")
public class CandidateStatusUpdateRequest {

    @Schema(description = "新状态 code（CandidateInterviewStatusEnum）", example = "FIRST_ROUND")
    @NotBlank(message = "状态不能为空")
    private String status;
}
