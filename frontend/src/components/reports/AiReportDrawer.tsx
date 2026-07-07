/**
 * AI 评估报告 · Drawer 主入口
 *
 * 用法：
 * <AiReportDrawer
 *   open={open}
 *   candidateId={c.id}    // 优先按候选人取最新报告
 *   reportId={r.id}        // 直接按报告 ID 取
 *   onClose={() => setOpen(false)}
 * />
 *
 * - 候选人不传 reportId 时，按 candidateId 调 getLatestByCandidate
 * - 同时传 reportId 时，按 reportId 调 getReport（更精确）
 * - 加载 / 错误 / 空三态齐全
 */

import { Drawer, Skeleton, Empty, App as AntApp } from 'antd';
import { useQuery } from '@tanstack/react-query';
import { evaluationApi } from '@/api/evaluationApi';
import type { AiEvaluationReport } from '@/types/evaluation';

import { ReportHeader } from './ReportHeader';
import { ScoreSummary } from './ScoreSummary';
import { CompetencyRadar } from './CompetencyRadar';
import { MatchAnalysis } from './MatchAnalysis';
import { RiskNotice } from './RiskNotice';
import { InterviewTips } from './InterviewTips';
import { DisclaimerBanner } from './DisclaimerBanner';

import styles from './AiReportDrawer.module.css';

export interface AiReportDrawerProps {
  open: boolean;
  candidateId?: number;
  reportId?: number;
  candidateName?: string;
  onClose: () => void;
}

export function AiReportDrawer({
  open,
  candidateId,
  reportId,
  candidateName,
  onClose,
}: AiReportDrawerProps) {
  const { modal: _modal } = AntApp.useApp();

  const reportQ = useQuery<AiEvaluationReport>({
    queryKey: ['ai-report', { reportId, candidateId }],
    enabled: open && (!!reportId || !!candidateId),
    queryFn: () => {
      if (reportId) return evaluationApi.getReport(reportId);
      return evaluationApi.getLatestByCandidate(candidateId as number);
    },
    staleTime: 30_000,
    retry: 1,
  });

  return (
    <Drawer
      placement="right"
      width={780}
      open={open}
      onClose={onClose}
      destroyOnClose
      closable={false}
      title={null}
      className={styles.drawer}
      styles={{ body: { padding: '28px 32px' } }}
    >
      {reportQ.isError ? (
        <EmptyState
          title="报告加载失败"
          description={String((reportQ.error as Error)?.message ?? '请稍后再试')}
          onRetry={() => reportQ.refetch()}
        />
      ) : reportQ.isLoading || !reportQ.data ? (
        <Skeleton active paragraph={{ rows: 10 }} />
      ) : (
        <ReportContent
          report={reportQ.data}
          fallbackName={candidateName}
          onClose={onClose}
        />
      )}
    </Drawer>
  );
}

function ReportContent({
  report,
  fallbackName,
  onClose,
}: {
  report: AiEvaluationReport;
  fallbackName?: string;
  onClose: () => void;
}) {
  const displayName = report.candidateName ?? fallbackName ?? '候选人';
  return (
    <div className={styles.root}>
      <ReportHeader
        reportId={report.id}
        reportNo={report.reportNo}
        generatedAt={report.generatedAt}
        modelVersion={report.modelVersion}
        onClose={onClose}
      />

      <section className={styles.candidateBlock}>
        <div className={styles.candidateName}>{displayName}</div>
        <div className={styles.candidateMeta}>
          目标岗位 · {report.appliedJobName ?? '—'}
        </div>
      </section>

      <div className={styles.spacer} />

      <ScoreSummary report={report} />

      <section className={styles.section}>
        <SectionTitle>胜任力雷达</SectionTitle>
        <div className={styles.radarWrap}>
          <CompetencyRadar radar={report.radar} />
        </div>
      </section>

      <div className={styles.twoCol}>
        <section className={styles.col}>
          <SectionTitle accent="brand">匹配优势</SectionTitle>
          <MatchAnalysis items={report.strengths} />
        </section>
        <section className={styles.col}>
          <SectionTitle accent="warning">风险提示</SectionTitle>
          <RiskNotice items={report.risks} />
        </section>
      </div>

      <section className={styles.section}>
        <SectionTitle>面试建议</SectionTitle>
        <InterviewTips tips={report.interviewTips} />
      </section>

      <div className={styles.spacer} />

      <DisclaimerBanner text={report.disclaimer} />
    </div>
  );
}

function SectionTitle({
  children,
  accent = 'brand',
}: {
  children: React.ReactNode;
  accent?: 'brand' | 'warning';
}) {
  return (
    <div className={styles.sectionTitle}>
      <span
        className={`${styles.sectionDot} ${
          accent === 'brand' ? styles.dotBrand : styles.dotWarning
        }`}
      />
      {children}
    </div>
  );
}

function EmptyState({
  title,
  description,
  onRetry,
}: {
  title: string;
  description: string;
  onRetry: () => void;
}) {
  return (
    <Empty
      image={Empty.PRESENTED_IMAGE_SIMPLE}
      description={
        <div>
          <div style={{ color: 'var(--color-text-primary)', fontWeight: 600, marginBottom: 4 }}>
            {title}
          </div>
          <div style={{ color: 'var(--color-text-tertiary)', fontSize: 12 }}>
            {description}
          </div>
        </div>
      }
    >
      <a onClick={onRetry}>重新加载</a>
    </Empty>
  );
}