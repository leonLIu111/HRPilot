package com.miaopin.modules.ai.service.impl;

import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.AiReportStatusEnum;
import com.miaopin.common.enums.RiskLevelEnum;
import com.miaopin.modules.ai.eval.EvaluationRequest;
import com.miaopin.modules.ai.eval.EvaluationResult;
import com.miaopin.modules.ai.service.AiEvaluationService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Phase 12C: 候选人评估 Mock 实现。沿用 Phase 8 派生逻辑与
 * {@link MockReportComposer} 的内容生成器。
 *
 * 输出稳定：基于 candidateId ^ jobId 作为 seed；同一对 (candidateId, jobId)
 * 多次评估派生结果一致。
 *
 * 标记：
 * - aiProvider = "mock"
 * - aiModel = "mock-v1"
 * - aiGenerated = false（本次评估非真实模型）
 * - fallbackUsed = false（非兜底，主体就是 Mock）
 * - needsHumanReview = true（保守标记）
 * - disclaimer = {@code AiDisclaimer.TEXT}
 */
@Service
@ConditionalOnProperty(prefix = "miaopin.ai", name = "provider",
        havingValue = "mock", matchIfMissing = true)
public class MockEvaluationService implements AiEvaluationService {

    @Override
    public EvaluationResult evaluate(EvaluationRequest request) {
        if (request == null || request.candidateId() == null || request.jobId() == null) {
            throw new IllegalArgumentException("EvaluationRequest.candidateId 与 jobId 不能为空");
        }

        long seed = request.candidateId() ^ request.jobId();
        AiGradeEnum grade = pickGrade(seed);
        AiConclusionEnum conclusion = pickConclusion(seed);
        RiskLevelEnum risk = pickRisk(seed);
        int score = 50 + (int) (Math.abs(seed) % 41);
        int matchRate = 55 + (int) (Math.abs(seed * 7) % 41);
        int resumeCredibility = 60 + (int) (Math.abs(seed * 13) % 36);

        Map<String, Integer> radar = new LinkedHashMap<>(MockReportComposer.composeRadar(seed));
        String analysisJson = composeAnalysisJsonSafe(request, grade, conclusion, risk, seed);

        return EvaluationResult.of(
                grade, score, conclusion, matchRate, resumeCredibility, risk,
                radar, analysisJson,
                AiReportStatusEnum.SUCCESS, "mock-v1",
                "mock", "mock-v1",
                /* aiGenerated */ false,
                /* fallbackUsed */ false,
                /* needsHumanReview */ true,
                /* aiErrorSummary */ null);
    }

    private static String composeAnalysisJsonSafe(EvaluationRequest req,
                                                  AiGradeEnum grade,
                                                  AiConclusionEnum conclusion,
                                                  RiskLevelEnum risk,
                                                  long seed) {
        com.miaopin.modules.candidate.entity.CandidateEntity candidateStub =
                new com.miaopin.modules.candidate.entity.CandidateEntity();
        candidateStub.setName(req.candidateName() == null ? "候选人" : req.candidateName());
        com.miaopin.modules.job.entity.JobEntity jobStub =
                new com.miaopin.modules.job.entity.JobEntity();
        jobStub.setName(req.jobName() == null ? "目标岗位" : req.jobName());
        return MockReportComposer.composeAnalysisJson(candidateStub, jobStub,
                grade, conclusion, risk, seed);
    }

    /* ============ seed 算法（保留 Phase 8 行为） ============ */

    private static AiGradeEnum pickGrade(long seed) {
        int mod = (int) (Math.abs(seed) % 4);
        return switch (mod) {
            case 0 -> AiGradeEnum.A;
            case 1 -> AiGradeEnum.B;
            case 2 -> AiGradeEnum.C;
            default -> AiGradeEnum.D;
        };
    }

    private static AiConclusionEnum pickConclusion(long seed) {
        int mod = (int) (Math.abs(seed) % 5);
        return switch (mod) {
            case 0 -> AiConclusionEnum.STRONGLY_RECOMMEND;
            case 1 -> AiConclusionEnum.RECOMMEND;
            case 2 -> AiConclusionEnum.CAUTIOUS_RECOMMEND;
            case 3 -> AiConclusionEnum.NOT_RECOMMEND_YET;
            default -> AiConclusionEnum.NOT_RECOMMEND;
        };
    }

    private static RiskLevelEnum pickRisk(long seed) {
        int mod = (int) (Math.abs(seed) % 5);
        return switch (mod) {
            case 0 -> RiskLevelEnum.LOW;
            case 1 -> RiskLevelEnum.LOW_MID;
            case 2 -> RiskLevelEnum.MID;
            case 3 -> RiskLevelEnum.MID_HIGH;
            default -> RiskLevelEnum.HIGH;
        };
    }
}
