/**
 * Dashboard 数据结构（与后端 PLAN §10 锁定口径对齐）。Phase 4
 */

export interface Overview {
  talentPoolTotal: number;
  interviewCount: number;
  offerJobCount: number;
  onboardedCount: number;
  hireCompletionRate: number;
  keyHireCompletionRate: number;
  arrivalRate: number;
  hireConversionRate: number;
}

export interface CandidateTrendPoint {
  date: string;
  count: number;
}

export interface JobCategoryDistribution {
  category: string;
  count: number;
}

export interface FunnelData {
  applied: number;
  screened: number;
  firstRound: number;
  secondRound: number;
  offered: number;
  onboarded: number;
}

export interface DepartmentProgress {
  department: string;
  totalHc: number;
  onboardedHc: number;
  rate: number;
}

export interface DateRangeQuery {
  startDate?: string;
  endDate?: string;
}