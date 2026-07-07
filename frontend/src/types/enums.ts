/**
 * 前端公共枚举映射：英文 code → 中文 label
 * 与 PLAN_v1.1 §7 锁定对齐；前端只存 code，提交也用 code。
 * Phase 5 引入；后续 Candidate / Interview / TalentPool 复用。
 */

export type EnumTone = 'neutral' | 'brand' | 'success' | 'warning' | 'danger' | 'info';

/* ============ Job ============ */

export const RecruitTypeLabel: Record<string, string> = {
  SOCIAL_RECRUITMENT: '社招',
  CAMPUS_RECRUITMENT: '校招',
  REFERRAL: '内推',
  OUTSOURCING: '外包',
  INTERNSHIP: '实习',
};

export const RecruitTypeOptions: Array<{ value: string; label: string }> = [
  { value: 'SOCIAL_RECRUITMENT', label: '社招' },
  { value: 'CAMPUS_RECRUITMENT', label: '校招' },
  { value: 'REFERRAL',           label: '内推' },
  { value: 'OUTSOURCING',        label: '外包' },
  { value: 'INTERNSHIP',         label: '实习' },
];

export const JobCategoryLabel: Record<string, string> = {
  TECH: '技术',
  PRODUCT: '产品',
  DESIGN: '设计',
  MARKETING: '市场',
  SALES: '销售',
  HR: '人力资源',
  OPERATION: '运营',
  OTHER: '其他',
};

export const JobCategoryOptions: Array<{ value: string; label: string }> = [
  { value: 'TECH',      label: '技术' },
  { value: 'PRODUCT',   label: '产品' },
  { value: 'DESIGN',    label: '设计' },
  { value: 'MARKETING', label: '市场' },
  { value: 'SALES',     label: '销售' },
  { value: 'HR',        label: '人力资源' },
  { value: 'OPERATION', label: '运营' },
  { value: 'OTHER',     label: '其他' },
];

export const JobStatusLabel: Record<string, string> = {
  DRAFT: '草稿',
  IN_PROGRESS: '进行中',
  PAUSED: '暂停',
  CLOSED: '已关闭',
  FINISHED: '已完成',
};

/** API 接受 RECRUITING 别名（与后端 JobConverter 一致） */
export const JobStatusOptions: Array<{ value: string; label: string }> = [
  { value: 'DRAFT',       label: '草稿' },
  { value: 'IN_PROGRESS', label: '进行中' },
  { value: 'RECRUITING',  label: '招聘中（IN_PROGRESS 别名）' },
  { value: 'PAUSED',      label: '暂停' },
  { value: 'CLOSED',      label: '已关闭' },
  { value: 'FINISHED',    label: '已完成' },
];

export const JobStatusTone: Record<string, EnumTone> = {
  DRAFT: 'neutral',
  IN_PROGRESS: 'brand',
  PAUSED: 'warning',
  CLOSED: 'danger',
  FINISHED: 'success',
};

/* ============ Candidate（Phase 7 扩展） ============ */

export const CandidateSourceLabel: Record<string, string> = {
  IMPORT: '手工导入',
  BOSS: 'Boss 直聘',
  ZHILIAN: '智联招聘',
  LIEPIN: '猎聘',
  AI_POOL: 'AI 报告入库',
};

export const CandidateStatusOptions: Array<{ value: string; label: string }> = [
  { value: 'TO_SCREEN',    label: '待筛选' },
  { value: 'TO_EVALUATE',  label: '待评估' },
  { value: 'EVALUATING',   label: '评估中' },
  { value: 'FIRST_ROUND',  label: '一面' },
  { value: 'SECOND_ROUND', label: '二面' },
  { value: 'THIRD_ROUND',  label: '三面' },
  { value: 'OFFER',        label: 'Offer' },
  { value: 'ONBOARDED',    label: '已入职' },
  { value: 'REJECTED',     label: '已淘汰' },
];

export const CandidateStatusLabel: Record<string, string> = {
  TO_SCREEN: '待筛选',
  TO_EVALUATE: '待评估',
  EVALUATING: '评估中',
  FIRST_ROUND: '一面',
  SECOND_ROUND: '二面',
  THIRD_ROUND: '三面',
  OFFER: 'Offer',
  ONBOARDED: '已入职',
  REJECTED: '已淘汰',
};

export const CandidateStatusTone: Record<string, EnumTone> = {
  TO_SCREEN: 'neutral',
  TO_EVALUATE: 'neutral',
  EVALUATING: 'warning',
  FIRST_ROUND: 'info',
  SECOND_ROUND: 'info',
  THIRD_ROUND: 'info',
  OFFER: 'brand',
  ONBOARDED: 'success',
  REJECTED: 'danger',
};

export const PoolStatusLabel: Record<string, string> = {
  IN_POOL: '在库',
  NOT_IN_POOL: '不在库',
};

export const PoolStatusTone: Record<string, EnumTone> = {
  IN_POOL: 'brand',
  NOT_IN_POOL: 'neutral',
};

/* ============ Interview（Phase 9） ============ */

export const InterviewStatusLabel: Record<string, string> = {
  TO_SCHEDULE: '待安排',
  IN_PROGRESS: '进行中',
  DONE: '已完成',
  REJECTED: '已淘汰',
};

export const InterviewStatusTone: Record<string, EnumTone> = {
  TO_SCHEDULE: 'neutral',
  IN_PROGRESS: 'info',
  DONE: 'success',
  REJECTED: 'danger',
};

export const InterviewStatusOptions: Array<{ value: string; label: string }> = [
  { value: 'TO_SCHEDULE', label: '待安排' },
  { value: 'IN_PROGRESS', label: '进行中' },
  { value: 'DONE',        label: '已完成' },
  { value: 'REJECTED',    label: '已淘汰' },
];

export const EntryStatusLabel: Record<string, string> = {
  NOT_OFFERED: '未 Offer',
  OFFERED: '已 Offer',
  PENDING_JOIN: '待入职',
  ONBOARDED: '已入职',
  GAVE_UP: '放弃入职',
};

export const EntryStatusTone: Record<string, EnumTone> = {
  NOT_OFFERED: 'neutral',
  OFFERED: 'brand',
  PENDING_JOIN: 'warning',
  ONBOARDED: 'success',
  GAVE_UP: 'danger',
};

export const EntryStatusOptions: Array<{ value: string; label: string }> = [
  { value: 'NOT_OFFERED',  label: '未 Offer' },
  { value: 'OFFERED',      label: '已 Offer' },
  { value: 'PENDING_JOIN', label: '待入职' },
  { value: 'ONBOARDED',    label: '已入职' },
  { value: 'GAVE_UP',      label: '放弃入职' },
];

export const InterviewRoundLabel: Record<string, string> = {
  FIRST_ROUND: '一面',
  SECOND_ROUND: '二面',
  THIRD_ROUND: '三面',
};

export const InterviewRoundTone: Record<string, EnumTone> = {
  FIRST_ROUND: 'info',
  SECOND_ROUND: 'info',
  THIRD_ROUND: 'info',
};

export const InterviewRoundOptions: Array<{ value: string; label: string }> = [
  { value: 'FIRST_ROUND',  label: '一面' },
  { value: 'SECOND_ROUND', label: '二面' },
  { value: 'THIRD_ROUND',  label: '三面' },
];

/* ============ Talent Pool（Phase 9） ============ */

export const TalentPoolSourceLabel: Record<string, string> = {
  CANDIDATE: '候选人移入',
  INTERVIEW: '面试流转',
  AI_POOL: 'AI 报告入库',
};

export const TalentPoolSourceTone: Record<string, EnumTone> = {
  CANDIDATE: 'brand',
  INTERVIEW: 'info',
  AI_POOL: 'success',
};

/* ============ AI Report（Phase 8 用） ============ */

export const AiGradeLabel: Record<string, string> = {
  A: 'A 强匹配',
  B: 'B 基本匹配',
  C: 'C 弱匹配',
  D: 'D 明显不匹配',
};

export const AiGradeOptions: Array<{ value: string; label: string }> = [
  { value: 'A', label: 'A 强匹配' },
  { value: 'B', label: 'B 基本匹配' },
  { value: 'C', label: 'C 弱匹配' },
  { value: 'D', label: 'D 明显不匹配' },
];

export const AiConclusionLabel: Record<string, string> = {
  STRONGLY_RECOMMEND: '强烈推荐',
  RECOMMEND: '建议推进',
  CAUTIOUS_RECOMMEND: '谨慎推进',
  NOT_RECOMMEND_YET: '暂不建议推进',
  NOT_RECOMMEND: '不推荐',
};

export const RiskLevelLabel: Record<string, string> = {
  LOW: '低',
  LOW_MID: '中低',
  MID: '中',
  MID_HIGH: '中高',
  HIGH: '高',
};

export const AiGradeTone: Record<string, EnumTone> = {
  A: 'success',
  B: 'brand',
  C: 'warning',
  D: 'danger',
};

/* ============ Helpers ============ */

export const labelOf = (code: string | undefined | null, map: Record<string, string>): string => {
  if (code == null) return '—';
  return map[code] ?? code;
};

export const toneOf = (code: string | undefined | null, map: Record<string, EnumTone>): EnumTone => {
  if (code == null) return 'neutral';
  return map[code] ?? 'neutral';
};