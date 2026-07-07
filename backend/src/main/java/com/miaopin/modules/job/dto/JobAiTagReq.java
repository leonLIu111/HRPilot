package com.miaopin.modules.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/** 岗位 AI 标签请求。Phase 2B */
@Data
@Schema(description = "岗位 AI 标签请求")
public class JobAiTagReq {

    @Schema(description = "分组 code（SKILL/EXPERIENCE/GENERAL）", example = "SKILL")
    @NotBlank(message = "分组不能为空")
    private String groupType;

    @Schema(description = "标签名", example = "Java")
    @NotBlank(message = "标签名不能为空")
    private String tagName;

    @Schema(description = "来源（AI/MANUAL/CUSTOM）", example = "AI")
    private String source = "MANUAL";

    @Schema(description = "置信度 0-1")
    private BigDecimal confidence;
}
