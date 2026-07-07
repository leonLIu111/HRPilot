package com.miaopin.modules.ai_evaluation_report.repository;

import com.miaopin.modules.ai_evaluation_report.entity.AiEvaluationReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AiEvaluationReportRepository extends JpaRepository<AiEvaluationReportEntity, Long> {

    /**
     * Phase 7：取候选人某岗位最新一份报告；用于 create-or-update 语义。
     */
    Optional<AiEvaluationReportEntity> findFirstByCandidateIdAndJobIdOrderByCreatedAtDesc(
            Long candidateId, Long jobId);

    /**
     * Phase 8：取候选人最新一份报告（跨岗位），用于详情页快捷入口。
     */
    Optional<AiEvaluationReportEntity> findFirstByCandidateIdOrderByCreatedAtDesc(Long candidateId);
}