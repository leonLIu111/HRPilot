/**
 * Interview 相关类型（与后端 /api/v1/interviews 对齐）。Phase 9
 */

export type InterviewStatusCode = 'TO_SCHEDULE' | 'IN_PROGRESS' | 'DONE' | 'REJECTED';
export type EntryStatusCode =
  | 'NOT_OFFERED' | 'OFFERED' | 'PENDING_JOIN' | 'ONBOARDED' | 'GAVE_UP';
export type InterviewRoundCode = 'FIRST_ROUND' | 'SECOND_ROUND' | 'THIRD_ROUND';

export interface Interview {
  id: number;
  candidateId: number;
  candidateName: string | null;
  jobId: number;
  jobName: string | null;
  round: InterviewRoundCode;
  interviewTime: string | null;
  status: InterviewStatusCode;
  offerJoinDate: string | null;
  entryStatus: EntryStatusCode | null;
  actualJoinDate: string | null;
  interviewer: string | null;
  createdAt: string | null;
  updatedAt: string | null;
}

export interface InterviewQuery {
  candidateName?: string;
  jobName?: string;
  status?: InterviewStatusCode;
  entryStatus?: EntryStatusCode;
  pageNum?: number;
  pageSize?: number;
}

export interface InterviewCreatePayload {
  candidateId: number;
  jobId: number;
  round: InterviewRoundCode;
  interviewTime: string;
  status?: InterviewStatusCode;
  interviewer?: string;
  offerJoinDate?: string;
}

export interface InterviewUpdatePayload {
  round?: InterviewRoundCode;
  interviewTime?: string;
  status?: InterviewStatusCode;
  interviewer?: string;
  offerJoinDate?: string;
}

export interface InterviewStatusPatchPayload {
  status: InterviewStatusCode;
}

export interface InterviewOnboardingPatchPayload {
  entryStatus: EntryStatusCode;
  offerJoinDate?: string;
  actualJoinDate?: string;
}