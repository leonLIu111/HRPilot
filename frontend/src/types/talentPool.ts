/**
 * Talent Pool 相关类型（与后端 /api/v1/talent-pool 对齐）。Phase 9
 */

export type TalentPoolSourceCode = 'CANDIDATE' | 'INTERVIEW' | 'AI_POOL';

export interface TalentPoolItem {
  id: number;
  candidateId: number;
  candidateName: string | null;
  targetJobId: number | null;
  appliedJobName: string | null;
  aiGrade: 'A' | 'B' | 'C' | 'D' | null;
  resumeVersion: number | null;
  latestResumeId: number | null;
  source: TalentPoolSourceCode;
  enteredAt: string | null;
  remark: string | null;
  createdAt: string | null;
}

export interface TalentPoolQuery {
  candidateName?: string;
  jobName?: string;
  aiGrade?: 'A' | 'B' | 'C' | 'D';
  pageNum?: number;
  pageSize?: number;
}

export interface AddToPoolPayload {
  remark?: string;
}