package com.miaopin.modules.candidate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/** 候选人分页查询请求。Phase 2C */
@Data
@Schema(description = "候选人分页查询请求")
public class CandidateQueryRequest {

    @Schema(description = "姓名 / 联系方式模糊搜索")
    private String keyword;

    @Schema(description = "候选人面试主状态 code（CandidateInterviewStatusEnum）", example = "FIRST_ROUND")
    private String status;

    @Schema(description = "目标岗位 id")
    private Long targetJobId;

    @Schema(description = "AI 评估等级（A/B/C/D）", example = "A")
    private String evaluationGrade;

    @Schema(description = "页码 1-based", example = "1")
    @Min(value = 1, message = "pageNum 必须 >= 1")
    private Integer pageNum = 1;

    @Schema(description = "页大小 1-100", example = "20")
    @Min(value = 1)
    @Max(value = 100)
    private Integer pageSize = 20;
}
