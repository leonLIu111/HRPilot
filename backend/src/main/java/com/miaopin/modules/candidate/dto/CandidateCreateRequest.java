package com.miaopin.modules.candidate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** 候选人创建请求。Phase 2C */
@Data
@Schema(description = "候选人创建请求")
public class CandidateCreateRequest {

    @Schema(description = "姓名", example = "张三")
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "联系方式（邮箱）", example = "zhangsan@example.com")
    @Email(message = "联系方式必须是合法邮箱")
    private String contact;

    @Schema(description = "目标岗位 id", example = "1")
    private Long targetJobId;

    @Schema(description = "来源 code（CandidateSourceEnum）", example = "BOSS")
    private String source;

    @Schema(description = "初始面试主状态 code", example = "TO_SCREEN")
    private String status;
}
