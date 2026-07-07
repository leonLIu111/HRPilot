/**
 * Job 类型（与后端 Phase 2B + Phase 5 JobResponse / JobDetailResponse 对齐）。Phase 5
 */

export interface Job {
  id: number;
  title: string;
  recruitmentType: string;
  jobCategory: string;
  department: string;
  headcount: number;
  salaryMin: number;
  salaryMax: number;
  status: string;
  keyPosition: boolean;
  workType: string;
  location: string;
  priority: string | null;
  recruiter: string | null;
  startDate: string;
  tagCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface JobAiTag {
  id: number;
  groupType: string;
  tagName: string;
  source: string;
  confidence: number | null;
}

export interface JobDetail extends Omit<Job, 'tagCount'> {
  jobDescription: string;
  jobRequirement: string;
  tags: JobAiTag[];
}

export interface JobQuery {
  keyword?: string;
  recruitmentType?: string;
  jobCategory?: string;
  status?: string;
  pageNum?: number;
  pageSize?: number;
}

export interface JobCreatePayload {
  title: string;
  recruitmentType: string;
  jobCategory: string;
  status: string;
  department: string;
  headcount: number;
  salaryMin: number;
  salaryMax: number;
  jobDescription: string;
  jobRequirement: string;
  tags?: Array<{ groupType: string; tagName: string; source?: string; confidence?: number }>;
}

export interface JobUpdatePayload {
  title?: string;
  recruitmentType?: string;
  jobCategory?: string;
  department?: string;
  headcount?: number;
  salaryMin?: number;
  salaryMax?: number;
  jobDescription?: string;
  jobRequirement?: string;
  tags?: JobCreatePayload['tags'];
}

export interface JobStatusUpdatePayload {
  status: string;
}