/**
 * Job API 客户端。Phase 5
 * 7 端点路径：/jobs, /jobs/{id}, /jobs (POST), /jobs/{id} (PUT),
 *            /jobs/{id}/status (PATCH), /jobs/{id} (DELETE), /jobs/batch (DELETE)
 */

import { get, post, put, patch, del } from './client';
import type { PageResponse } from './types';
import type {
  Job,
  JobDetail,
  JobQuery,
  JobCreatePayload,
  JobUpdatePayload,
  JobStatusUpdatePayload,
} from '@/types/job';

function qs(query: JobQuery): string {
  const sp = new URLSearchParams();
  if (query.keyword) sp.set('keyword', query.keyword);
  if (query.recruitmentType) sp.set('recruitmentType', query.recruitmentType);
  if (query.jobCategory) sp.set('jobCategory', query.jobCategory);
  if (query.status) sp.set('status', query.status);
  if (query.pageNum) sp.set('pageNum', String(query.pageNum));
  if (query.pageSize) sp.set('pageSize', String(query.pageSize));
  const s = sp.toString();
  return s ? `?${s}` : '';
}

export const jobApi = {
  list(query: JobQuery = {}) {
    return get<PageResponse<Job>>(`/jobs${qs(query)}`);
  },

  getDetail(id: number) {
    return get<JobDetail>(`/jobs/${id}`);
  },

  create(payload: JobCreatePayload) {
    return post<JobDetail, JobCreatePayload>('/jobs', payload);
  },

  update(id: number, payload: JobUpdatePayload) {
    return put<JobDetail, JobUpdatePayload>(`/jobs/${id}`, payload);
  },

  updateStatus(id: number, payload: JobStatusUpdatePayload) {
    return patch<void, JobStatusUpdatePayload>(`/jobs/${id}/status`, payload);
  },

  delete(id: number) {
    return del<void>(`/jobs/${id}`);
  },

  batchDelete(ids: number[]) {
    return del<number>('/jobs/batch', { data: { ids } });
  },
};