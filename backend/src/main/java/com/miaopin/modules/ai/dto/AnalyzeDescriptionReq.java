package com.miaopin.modules.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AnalyzeDescriptionReq {
    @NotBlank(message = "招聘需求文本不能为空")
    private String requirementText;
}
