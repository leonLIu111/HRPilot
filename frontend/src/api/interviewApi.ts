/**
 * Interview API 客户端。Phase 9
 * - GET    /api/v1/interviews
 * - GET    /api/v1/interviews/{id}
 * - POST   /api/v1/interviews
 * - PUT    /api/v1/interviews/{id}
 * - PATCH  /api/v1/interviews/{id}/status
 * - PATCH  /api/v1/interviews/{id}/onboarding
 * - DELETE /api/v1/interviews/{id}
 */

import { del, get, patch, post, put } from './client';
import type { PageResponse } from './types';
import type {
  Interview,
  InterviewCreatePayload,
  InterviewOnboardingPatchPayload,
  InterviewQuery,
  InterviewStatusPatchPayload,
  InterviewUpdatePayload,
} from '@/types/interview';

function qs(q: InterviewQuery): string {
  const sp = new URLSearchParams();
  if (q.candidateName) sp.set('candidateName', q.candidateName);
  if (q.jobName) sp.set('jobName', q.jobName);
  if (q.status) sp.set('status', q.status);
  if (q.entryStatus) sp.set('entryStatus', q.entryStatus);
  if (q.pageNum) sp.set('pageNum', String(q.pageNum));
  if (q.pageSize) sp.set('pageSize', String(q.pageSize));
  const s = sp.toString();
  return s ? `?${s}` : '';
}

export const interviewApi = {
  list(query: InterviewQuery = {}) {
    return get<PageResponse<Interview>>(`/interviews${qs(query)}`);
  },
  getDetail(id: number) {
    return get<Interview>(`/interviews/${id}`);
  },
  create(payload: InterviewCreatePayload) {
    return post<Interview, InterviewCreatePayload>('/interviews', payload);
  },
  update(id: number, payload: InterviewUpdatePayload) {
    return put<Interview, InterviewUpdatePayload>(`/interviews/${id}`, payload);
  },
  updateStatus(id: number, payload: InterviewStatusPatchPayload) {
    return patch<void, InterviewStatusPatchPayload>(`/interviews/${id}/status`, payload);
  },
  updateOnboarding(id: number, payload: InterviewOnboardingPatchPayload) {
    return patch<void, InterviewOnboardingPatchPayload>(`/interviews/${id}/onboarding`, payload);
  },
  delete(id: number) {
    return del<void>(`/interviews/${id}`);
  },
};