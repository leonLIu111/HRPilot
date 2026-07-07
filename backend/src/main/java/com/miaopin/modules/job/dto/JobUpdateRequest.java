package com.miaopin.modules.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.util.List;

/** 岗位更新请求（部分字段可选）。Phase 2B */
@Data
@Schema(description = "岗位更新请求（部分字段可选）")
public class JobUpdateRequest {

    @Schema(description = "岗位名称")
    private String title;

    @Schema(description = "招聘类型 code")
    private String recruitmentType;

    @Schema(description = "岗位类别 code")
    private String jobCategory;

    @Schema(description = "部门")
    private String department;

    @Schema(description = "招聘人数")
    @Min(value = 1, message = "招聘人数必须 > 0")
    private Integer headcount;

    @Schema(description = "薪资下限")
    @Min(value = 0, message = "薪资下限必须 >= 0")
    private Integer salaryMin;

    @Schema(description = "薪资上限")
    @Min(value = 0, message = "薪资上限必须 >= 0")
    private Integer salaryMax;

    @Schema(description = "岗位描述")
    private String jobDescription;

    @Schema(description = "岗位要求")
    private String jobRequirement;

    @Schema(description = "AI 标签（替换式）")
    @Valid
    private List<JobAiTagReq> tags;
}
