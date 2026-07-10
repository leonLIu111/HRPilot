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

    /* ====== Phase 12C: 真实大模型评估元信息 ====== */

    /** Provider 标识：mock / deepseek / ...; NULL 表示旧数据 */
    @Column(name = "ai_provider", length = 32)
    private String aiProvider;

    /** 真实模型名：deepseek-v3 / deepseek-r1 / ...; NULL 表示旧数据 */
    @Column(name = "ai_model", length = 64)
    private String aiModel;

    /** 本次评估是否由 AI 模型生成（1=真模型，0=Mock）。默认 0 兼容旧数据。 */
    @Column(name = "ai_generated", nullable = false)
    private boolean aiGenerated = false;

    /** 本次评估是否降级到 Mock（true=走兜底）。默认 false 兼容旧数据。 */
    @Column(name = "fallback_used", nullable = false)
    private boolean fallbackUsed = false;

    /**
     * 是否需要人工二次确认；AI 输出不确定 / 超长 / 命中规则时为 true。
     * 默认 true：保守标记，避免 AI 直接被当作决策。
     */
    @Column(name = "needs_human_review", nullable = false)
    private boolean needsHumanReview = true;

    /** 错误摘要（不写 prompt / 不写简历原文）；最多 255 字符。 */
    @Column(name = "ai_error_summary", length = 255)
    private String aiErrorSummary;
}
