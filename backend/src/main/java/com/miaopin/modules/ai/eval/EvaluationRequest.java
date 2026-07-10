package com.miaopin.modules.ai.eval;

/**
 * Phase 12C: 候选人评估请求（业务无关上下文）。
 *
 * 不直接暴露 JPA entity，方便 Provider 实现接 mock / 接真实 AI。
 *
 * 字段：
 * - candidateId / jobId 用于最终持久化与去重；
 * - candidateName / contact 等仅做 prompt 拼接参考，**不写回 entity**，
 *   也**不在 info 日志打印**；
 * - resumeSummary：Phase 12C 沿用 Phase 8 现有占位文本，不解析真实简历（明确禁止）。
 */
public record EvaluationRequest(
        Long candidateId,
        String candidateName,
        String contact,
        String appliedJobName,
        Long jobId,
        String jobName,
        String jobCategory,
        String jobDescription,
        String jobRequirement,
        String resumeSummary
) {

    /** 简化构造函数，便于测试与可选字段。 */
    public static EvaluationRequest of(Long candidateId, String candidateName,
                                       Long jobId, String jobName,
                                       String jobDescription, String jobRequirement,
                                       String resumeSummary) {
        return new EvaluationRequest(
                candidateId, candidateName, null, null,
                jobId, jobName, null, jobDescription, jobRequirement,
                resumeSummary);
    }
}
