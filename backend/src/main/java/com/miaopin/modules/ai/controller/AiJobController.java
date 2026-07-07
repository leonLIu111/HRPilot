package com.miaopin.modules.ai.controller;

import com.miaopin.common.api.R;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;
import com.miaopin.modules.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 岗位相关 API。Phase 6
 * 前缀：/api/v1/ai/jobs
 * 仅承载 AI 辅助分析 / 生成；最终保存仍走 POST /api/v1/jobs。
 */
@Tag(name = "AI · Job", description = "AI 辅助创建岗位（Mock）")
@RestController
@RequestMapping("/api/v1/ai/jobs")
@RequiredArgsConstructor
public class AiJobController {

    private final AiService aiService;

    @Operation(summary = "分析招聘需求，返回建议标题/分类/招聘类型/三组标签")
    @PostMapping("/analyze-description")
    public R<AnalyzeDescriptionResp> analyzeDescription(
            @Valid @RequestBody AnalyzeDescriptionReq request) {
        return R.ok(aiService.analyzeDescription(request));
    }

    @Operation(summary = "用自然语言 + 选中标签生成岗位结构化草稿")
    @PostMapping("/fill-form")
    public R<FillFormResp> fillForm(@Valid @RequestBody FillFormReq request) {
        return R.ok(aiService.fillForm(request));
    }
}
