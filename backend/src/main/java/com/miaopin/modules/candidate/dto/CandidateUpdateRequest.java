package com.miaopin.modules.candidate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.Data;

/** 候选人更新请求（部分字段可选）。Phase 2C */
@Data
@Schema(description = "候选人更新请求（部分字段可选）")
public class CandidateUpdateRequest {

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "联系方式（邮箱）")
    @Email(message = "联系方式必须是合法邮箱")
    private String contact;

    @Schema(description = "目标岗位 id")
    private Long targetJobId;

    @Schema(description = "来源 code")
    private String source;

    @Schema(description = "AI 评估等级")
    private String evaluationGrade;
}
