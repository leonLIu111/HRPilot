/**
 * AI 评估报告 · 综合评分卡
 * 大数字综合评分 + 等级 + 结论 + 三件套（匹配度 / 简历完整度 / 风险等级）
 */

import { Tag } from 'antd';
import {
  AiGradeLabel,
  AiGradeTone,
  AiConclusionLabel,
  RiskLevelLabel,
  type EnumTone,
} from '@/types/enums';
import type { AiEvaluationReport } from '@/types/evaluation';
import styles from './ScoreSummary.module.css';

export interface ScoreSummaryProps {
  report: AiEvaluationReport;
}

const RISK_TONE: Record<string, EnumTone> = {
  LOW: 'success',
  LOW_MID: 'brand',
  MID: 'warning',
  MID_HIGH: 'warning',
  HIGH: 'danger',
};

export function ScoreSummary({ report }: ScoreSummaryProps) {
  const gradeTone = AiGradeTone[report.grade] ?? 'neutral';
  const riskTone = RISK_TONE[report.riskLevel] ?? 'neutral';

  return (
    <section className={styles.root}>
      <div className={styles.scoreBlock}>
        <div className={styles.scoreLabel}>综合评分</div>
        <div className={styles.scoreRow}>
          <span className={`${styles.score} ${styles[`grade-${gradeTone}`]}`}>
            {report.score}
          </span>
          <span className={styles.scoreUnit}>/ 100</span>
        </div>
        <div className={styles.gradeRow}>
          <Tag
            style={{
              borderRadius: 999,
              padding: '2px 14px',
              fontWeight: 600,
              fontSize: 12,
              background:
                gradeTone === 'success' ? 'var(--color-success-soft)' :
                gradeTone === 'warning' ? 'var(--color-warning-soft)' :
                gradeTone === 'danger'  ? 'var(--color-danger-soft)' :
                                           'var(--color-brand-50)',
              color:
                gradeTone === 'success' ? 'var(--color-success)' :
                gradeTone === 'warning' ? 'var(--color-warning)' :
                gradeTone === 'danger'  ? 'var(--color-danger)' :
                                           'var(--color-brand-700)',
              border: 'none',
            }}
          >
            {AiGradeLabel[report.grade] ?? report.grade}
          </Tag>
          <span className={styles.conclusion}>
            {AiConclusionLabel[report.conclusion] ?? report.conclusion}
          </span>
        </div>
      </div>

      <div className={styles.kpiGrid}>
        <KpiCell
          label="岗位匹配度"
          value={`${report.matchRate}%`}
          hint="基于简历与岗位 JD 解析"
        />
        <KpiCell
          label="简历完整度"
          value={`${report.resumeCredibility}%`}
          hint="字段填写完整程度"
        />
        <KpiCell
          label="风险等级"
          value={RiskLevelLabel[report.riskLevel] ?? report.riskLevel}
          hint={riskTone === 'success' ? '整体稳定可推进'
              : riskTone === 'brand'   ? '常规面试节奏'
              : riskTone === 'warning' ? '建议面试重点验证'
              :                            '建议谨慎推进'}
          tone={riskTone}
        />
      </div>
    </section>
  );
}

function KpiCell({
  label,
  value,
  hint,
  tone = 'neutral',
}: {
  label: string;
  value: string;
  hint?: string;
  tone?: EnumTone;
}) {
  return (
    <div className={styles.kpiCell}>
      <div className={styles.kpiLabel}>{label}</div>
      <div className={`${styles.kpiValue} ${styles[`tone-${tone}`]}`}>{value}</div>
      {hint && <div className={styles.kpiHint}>{hint}</div>}
    </div>
  );
}