package com.miaopin.modules.job.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/** 岗位分页查询请求。Phase 2B */
@Data
@Schema(description = "岗位分页查询请求")
public class JobQueryRequest {

    @Schema(description = "岗位名称模糊搜索")
    private String keyword;

    @Schema(description = "招聘类型 code（RecruitTypeEnum）")
    private String recruitmentType;

    @Schema(description = "岗位类别 code（JobCategoryEnum）")
    private String jobCategory;

    @Schema(description = "岗位状态 code（JobStatusEnum）")
    private String status;

    @Schema(description = "页码，1-based", example = "1")
    @Min(value = 1, message = "pageNum 必须 >= 1")
    private Integer pageNum = 1;

    @Schema(description = "页大小，1-100", example = "20")
    @Min(value = 1, message = "pageSize 必须 >= 1")
    @Max(value = 100, message = "pageSize 不能超过 100")
    private Integer pageSize = 20;
}
