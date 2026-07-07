/**
 * Dashboard API 客户端。Phase 4
 *
 * 通过 src/api/client.ts 的 axios 实例 + 解包 R<T> 信封。
 * 5 端点路径：/dashboard/{overview, candidate-trend, job-category, funnel, department-progress}
 * department-progress 由后端全量统计（PLAN §10.5），不接日期参数。
 */

import { get } from './client';
import type {
  Overview,
  CandidateTrendPoint,
  JobCategoryDistribution,
  FunnelData,
  DepartmentProgress,
  DateRangeQuery,
} from '@/types/dashboard';

function qs(params: DateRangeQuery): string {
  const sp = new URLSearchParams();
  if (params.startDate) sp.set('startDate', params.startDate);
  if (params.endDate) sp.set('endDate', params.endDate);
  const s = sp.toString();
  return s ? `?${s}` : '';
}

export const dashboardApi = {
  overview(params: DateRangeQuery = {}) {
    return get<Overview>(`/dashboard/overview${qs(params)}`);
  },

  candidateTrend(params: DateRangeQuery = {}) {
    return get<CandidateTrendPoint[]>(`/dashboard/candidate-trend${qs(params)}`);
  },

  jobCategoryDistribution(params: DateRangeQuery = {}) {
    return get<JobCategoryDistribution[]>(`/dashboard/job-category${qs(params)}`);
  },

  funnel(params: DateRangeQuery = {}) {
    return get<FunnelData>(`/dashboard/funnel${qs(params)}`);
  },

  departmentProgress() {
    return get<DepartmentProgress[]>('/dashboard/department-progress');
  },
};