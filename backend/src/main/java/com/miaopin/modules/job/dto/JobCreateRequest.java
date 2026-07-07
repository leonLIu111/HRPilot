package com.miaopin.modules.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 岗位创建请求。Phase 2B */
@Data
@Schema(description = "岗位创建请求")
public class JobCreateRequest {

    @Schema(description = "岗位名称", example = "高级 Java 工程师")
    @NotBlank(message = "岗位名称不能为空")
    private String title;

    @Schema(description = "招聘类型 code（RecruitTypeEnum）", example = "SOCIAL_RECRUITMENT")
    @NotBlank(message = "招聘类型不能为空")
    private String recruitmentType;

    @Schema(description = "岗位类别 code（JobCategoryEnum）", example = "TECH")
    @NotBlank(message = "岗位类别不能为空")
    private String jobCategory;

    @Schema(description = "岗位状态 code（JobStatusEnum，RECRUITING 是 IN_PROGRESS 别名）", example = "DRAFT")
    @NotBlank(message = "岗位状态不能为空")
    private String status;

    @Schema(description = "所属部门", example = "研发中心")
    @NotBlank(message = "部门不能为空")
    private String department;

    @Schema(description = "招聘人数", example = "1")
    @NotNull(message = "招聘人数不能为空")
    @Min(value = 1, message = "招聘人数必须 > 0")
    private Integer headcount;

    @Schema(description = "薪资下限 K", example = "25")
    @NotNull(message = "薪资下限不能为空")
    @Min(value = 0, message = "薪资下限必须 >= 0")
    private Integer salaryMin;

    @Schema(description = "薪资上限 K", example = "35")
    @NotNull(message = "薪资上限不能为空")
    @Min(value = 0, message = "薪资上限必须 >= 0")
    private Integer salaryMax;

    @Schema(description = "岗位描述（JD 职责）", example = "负责业务系统设计与开发")
    @NotBlank(message = "岗位描述不能为空")
    private String jobDescription;

    @Schema(description = "岗位要求（任职资格）", example = "5 年以上 Java 经验")
    @NotBlank(message = "岗位要求不能为空")
    private String jobRequirement;

    @Schema(description = "AI 标签（可空）")
    @Valid
    private List<JobAiTagReq> tags;
}
