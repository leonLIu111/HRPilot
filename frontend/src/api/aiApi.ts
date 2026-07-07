/**
 * AI API 客户端。Phase 6
 * 路径：/api/v1/ai/jobs/{analyze-description, fill-form}
 */

import { post } from './client';
import type {
  AnalyzeDescriptionReq,
  AnalyzeDescriptionResp,
  FillFormReq,
  FillFormResp,
} from '@/types/ai';

export const aiApi = {
  analyzeDescription(payload: AnalyzeDescriptionReq) {
    return post<AnalyzeDescriptionResp, AnalyzeDescriptionReq>(
      '/ai/jobs/analyze-description',
      payload,
    );
  },

  fillForm(payload: FillFormReq) {
    return post<FillFormResp, FillFormReq>('/ai/jobs/fill-form', payload);
  },
};