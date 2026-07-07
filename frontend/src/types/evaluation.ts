/**
 * AI 评估报告相关类型（与后端 /api/v1/ai/reports/* + /api/v1/candidates/{id}/evaluation-report 对齐）。
 * Phase 8
 */

export type AiConclusionCode =
  | 'STRONGLY_RECOMMEND'
  | 'RECOMMEND'
  | 'CAUTIOUS_RECOMMEND'
  | 'NOT_RECOMMEND_YET'
  | 'NOT_RECOMMEND';

export type AiGradeCode = 'A' | 'B' | 'C' | 'D';

export type RiskLevelCode = 'LOW' | 'LOW_MID' | 'MID' | 'MID_HIGH' | 'HIGH';

export type AiReportStatusCode = 'NOT_EVALUATED' | 'EVALUATING' | 'SUCCESS' | 'FAILED';

export interface AiReportItem {
  title: string;
  detail: string;
}

export interface AiEvaluationReport {
  id: number;
  reportNo: string;
  generatedAt: string | null;
  candidateId: number;
  candidateName: string | null;
  jobId: number | null;
  appliedJobName: string | null;
  score: number;
  grade: AiGradeCode;
  conclusion: AiConclusionCode;
  matchRate: number;
  resumeCredibility: number;
  riskLevel: RiskLevelCode;
  radar: Record<string, number>;
  strengths: AiReportItem[];
  risks: AiReportItem[];
  interviewTips: string[];
  status: AiReportStatusCode;
  modelVersion: string;
  disclaimer: string;
}

export interface AiDownloadResp {
  reportId: number;
  reportNo: string;
  format: 'pdf';
  sizeBytes: number;
  url: string;
  generatedAt: string;
}

export interface AiShareResp {
  reportId: number;
  shareToken: string;
  shareUrl: string;
  expireAt: string;
}