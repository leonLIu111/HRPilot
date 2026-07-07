/**
 * Talent Pool API 客户端。Phase 9
 * - GET    /api/v1/talent-pool
 * - GET    /api/v1/talent-pool/{id}
 * - POST   /api/v1/talent-pool/from-candidate/{candidateId}
 * - DELETE /api/v1/talent-pool/{id}
 */

import { del, get, post } from './client';
import type { PageResponse } from './types';
import type {
  AddToPoolPayload,
  TalentPoolItem,
  TalentPoolQuery,
} from '@/types/talentPool';

function qs(q: TalentPoolQuery): string {
  const sp = new URLSearchParams();
  if (q.candidateName) sp.set('candidateName', q.candidateName);
  if (q.jobName) sp.set('jobName', q.jobName);
  if (q.aiGrade) sp.set('aiGrade', q.aiGrade);
  if (q.pageNum) sp.set('pageNum', String(q.pageNum));
  if (q.pageSize) sp.set('pageSize', String(q.pageSize));
  const s = sp.toString();
  return s ? `?${s}` : '';
}

export const talentPoolApi = {
  list(query: TalentPoolQuery = {}) {
    return get<PageResponse<TalentPoolItem>>(`/talent-pool${qs(query)}`);
  },
  getDetail(id: number) {
    return get<TalentPoolItem>(`/talent-pool/${id}`);
  },
  addFromCandidate(candidateId: number, payload: AddToPoolPayload = {}) {
    return post<TalentPoolItem, AddToPoolPayload>(
      `/talent-pool/from-candidate/${candidateId}`,
      payload,
    );
  },
  remove(id: number) {
    return del<void>(`/talent-pool/${id}`);
  },
};