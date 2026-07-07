package com.miaopin.modules.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class FillFormReq {

    @NotBlank
    private String requirementText;

    /** 用户在 Step 2 选中的标签（结构与 AiTagResp 相同）。 */
    private List<AiTagResp> selectedTags;
}
