package com.miaopin.modules.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 岗位状态修改请求。Phase 2B */
@Data
@Schema(description = "岗位状态修改请求")
public class JobStatusUpdateRequest {

    @Schema(description = "新状态 code（RECRUITING 是 IN_PROGRESS 别名）", example = "IN_PROGRESS")
    @NotBlank(message = "状态不能为空")
    private String status;
}
