package com.miaopin.modules.ai.service;

import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;

/**
 * AI 服务抽象。Phase 6
 * 第一版为 Mock；保留接口签名以便未来替换真实大模型实现。
 */
public interface AiService {

    /**
     * 分析招聘需求：返回建议岗位标题 + 分类 + 招聘类型 + 三组标签（含 confidence）。
     */
    AnalyzeDescriptionResp analyzeDescription(AnalyzeDescriptionReq request);

    /**
     * 根据文本 + 选中标签生成岗位结构化草稿（含 JD 文本）。
     */
    FillFormResp fillForm(FillFormReq request);
}