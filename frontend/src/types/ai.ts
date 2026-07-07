/**
 * AI 类型（与后端 /api/v1/ai/jobs/* 对齐）。Phase 6
 */

export interface AnalyzeDescriptionReq {
  requirementText: string;
}

export interface AiTag {
  type: 'SKILL' | 'EXPERIENCE' | 'GENERAL';
  name: string;
  confidence: number;
}

export interface AnalyzeDescriptionResp {
  suggestedTitle: string;
  jobCategory: string;
  recruitmentType: string;
  defaultStatus: string;
  confidence: number;
  tags: AiTag[];
}

export interface FillFormReq {
  requirementText: string;
  selectedTags?: AiTag[];
}

export interface FillFormResp {
  suggestedTitle: string;
  jobCategory: string;
  recruitmentType: string;
  defaultStatus: string;
  department: string;
  headcount: number;
  salaryMin: number;
  salaryMax: number;
  jobDescription: string;
  jobRequirement: string;
  tags: AiTag[];
}

export type AiStep = 0 | 1 | 2;

export const AI_STEP_META: Record<AiStep, { title: string; description: string }> = {
  0: { title: '招聘需求描述', description: '用自然语言描述你想招的人，AI 会解析为岗位画像' },
  1: { title: 'AI 标签匹配',   description: '勾选与删除不匹配的标签，可加自定义标签' },
  2: { title: '岗位结构化',    description: 'AI 已填充表单，可微调后保存' },
};

export const AI_TAG_GROUP_LABEL: Record<AiTag['type'], string> = {
  SKILL: '技能维度',
  EXPERIENCE: '经验维度',
  GENERAL: '通用能力',
};

export interface AiJobTagPayload {
  groupType: 'SKILL' | 'EXPERIENCE' | 'GENERAL';
  tagName: string;
  source?: 'AI' | 'MANUAL' | 'CUSTOM';
  confidence?: number;
}