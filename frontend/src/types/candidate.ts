/**
 * Candidate 类型（与后端 Phase 2C + Phase 7 CandidateResponse / Detail / StartEvaluationResp 对齐）。
 */

export interface Candidate {
  id: number;
  name: string;
  contact: string | null;
  source: string;
  targetJobId: number | null;
  appliedJobName: string | null;
  status: string;
  poolStatus: string;
  evaluationGrade: string | null;
  resumeVersion: number;
  createdAt: string;
  updatedAt: string;
}

export interface CandidateDetail extends Omit<Candidate, 'evaluationGrade'> {
  latestResumeId: number | null;
  evaluationGrade: string | null;
}

export interface CandidateQuery {
  keyword?: string;
  status?: string;
  targetJobId?: number;
  evaluationGrade?: string;
  pageNum?: number;
  pageSize?: number;
}

export interface CandidateCreatePayload {
  name: string;
  contact?: string;
  targetJobId?: number;
  source?: string;
  status?: string;
}

export interface CandidateUpdatePayload {
  name?: string;
  contact?: string;
  targetJobId?: number;
  source?: string;
  evaluationGrade?: string;
}

export interface CandidateStatusUpdatePayload {
  status: string;
}

export interface StartEvaluationResp {
  candidateId: number;
  reportId: number;
  reportNo: string;
  grade: string;
  conclusion: string;
  score: number;
  modelVersion: string;
}

export interface ResumeUploadItem {
  fileName: string;
  fileType: string;
  fileSize: number;
  candidateId: number | null;
  ok: boolean;
  message: string;
}

export interface ResumeImportResp {
  total: number;
  success: number;
  failed: number;
  items: ResumeUploadItem[];
}

export interface ResumeFileMeta {
  id: number;
  candidateId: number;
  fileName: string;
  filePath: string;
  fileSize: number;
  fileType: string;
  parsedText: string | null;
  uploadTime: string;
}