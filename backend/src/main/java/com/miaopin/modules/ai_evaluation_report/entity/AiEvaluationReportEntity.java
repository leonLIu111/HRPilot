package com.miaopin.modules.ai_evaluation_report.entity;

import com.miaopin.common.entity.BaseEntity;
import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.AiReportStatusEnum;
import com.miaopin.common.enums.RiskLevelEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** AI 评估报告。PLAN §8.5 miaopin_ai_evaluation_report */
@Getter
@Setter
@Entity
@Table(
    name = "miaopin_ai_evaluation_report",
    indexes = {
        @Index(name = "idx_candidate", columnList = "candidate_id"),
        @Index(name = "idx_job", columnList = "job_id")
    }
)
public class AiEvaluationReportEntity extends BaseEntity {

    @Column(name = "report_no", nullable = false, length = 40, unique = true)
    private String reportNo;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(nullable = false)
    private Integer score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private AiGradeEnum grade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AiConclusionEnum conclusion;

    @Column(name = "match_rate", nullable = false)
    private Integer matchRate;

    @Column(name = "resume_credibility", nullable = false)
    private Integer resumeCredibility;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 10)
    private RiskLevelEnum riskLevel;

    @Column(name = "radar_json", nullable = false, columnDefinition = "TEXT")
    private String radarJson;

    @Column(name = "analysis_json", nullable = false, columnDefinition = "TEXT")
    private String analysisJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AiReportStatusEnum status;

    @Column(name = "model_version", nullable = false, length = 20)
    private String modelVersion;
}
