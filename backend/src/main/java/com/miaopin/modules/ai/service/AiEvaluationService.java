package com.miaopin.modules.ai.service;

import com.miaopin.modules.ai.eval.EvaluationRequest;
import com.miaopin.modules.ai.eval.EvaluationResult;

/**
 * Phase 12C: 候选人评估 Provider 中性接口。
 *
 * 由 {@code MockEvaluationService} / {@code DeepSeekEvaluationService}
 * 通过 {@code @ConditionalOnProperty(miaopin.ai.provider)} 互斥装载。
 *
 * 与 {@link AiService} 平行，不共用接口：
 * - {@link AiService}：岗位相关（analyze-description / fill-form）；
 * - {@code AiEvaluationService}：候选人评估（startEvaluation 链路）。
 *
 * 不做的事：
 * - 不输出"必须录用 / 必须淘汰"等绝对结论；
 * - 不基于敏感属性评价；
 * - 不臆造简历中不存在的内容。
 */
public interface AiEvaluationService {

    EvaluationResult evaluate(EvaluationRequest request);
}
