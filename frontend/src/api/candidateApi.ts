/**
 * Candidate API + Resume API 客户端。Phase 7
 * 7 Candidate 端点 + 1 Resume import + 1 evaluation trigger
 */

import axios from 'axios';
import { get, post, put, patch, del } from './client';
import type { PageResponse } from './types';
import type {
  Candidate,
  CandidateDetail,
  CandidateQuery,
  CandidateCreatePayload,
  CandidateUpdatePayload,
  CandidateStatusUpdatePayload,
  StartEvaluationResp,
  ResumeImportResp,
} from '@/types/candidate';

function qs(q: CandidateQuery): string {
  const sp = new URLSearchParams();
  if (q.keyword) sp.set('keyword', q.keyword);
  if (q.status) sp.set('status', q.status);
  if (q.targetJobId) sp.set('targetJobId', String(q.targetJobId));
  if (q.evaluationGrade) sp.set('evaluationGrade', q.evaluationGrade);
  if (q.pageNum) sp.set('pageNum', String(q.pageNum));
  if (q.pageSize) sp.set('pageSize', String(q.pageSize));
  const s = sp.toString();
  return s ? `?${s}` : '';
}

export const candidateApi = {
  list(query: CandidateQuery = {}) {
    return get<PageResponse<Candidate>>(`/candidates${qs(query)}`);
  },
  getDetail(id: number) {
    return get<CandidateDetail>(`/candidates/${id}`);
  },
  create(payload: CandidateCreatePayload) {
    return post<CandidateDetail, CandidateCreatePayload>('/candidates', payload);
  },
  update(id: number, payload: CandidateUpdatePayload) {
    return put<CandidateDetail, CandidateUpdatePayload>(`/candidates/${id}`, payload);
  },
  updateStatus(id: number, payload: CandidateStatusUpdatePayload) {
    return patch<void, CandidateStatusUpdatePayload>(`/candidates/${id}/status`, payload);
  },
  delete(id: number) {
    return del<void>(`/candidates/${id}`);
  },
  batchDelete(ids: number[]) {
    return del<number>('/candidates/batch', { data: { ids } });
  },
  startEvaluation(id: number) {
    return post<StartEvaluationResp>(`/candidates/${id}/evaluation`);
  },
};

export const resumeApi = {
  import(targetJobId: number, files: File[]) {
    const form = new FormData();
    form.append('targetJobId', String(targetJobId));
    for (const f of files) form.append('files', f);
    return axios.post<{ code: number; message: string; data: ResumeImportResp }>(
      '/api/v1/resumes/import',
      form,
      {
        headers: { 'Content-Type': 'multipart/form-data' },
        timeout: 60_000,
      },
    ).then((res) => res.data.data);
  },
};