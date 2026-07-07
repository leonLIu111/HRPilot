/**
 * AI 评估报告 API 客户端。Phase 8
 * - GET  /api/v1/ai/reports/{id}
 * - GET  /api/v1/candidates/{candidateId}/evaluation-report
 * - POST /api/v1/ai/reports/{id}/download  （Mock：返回 PDF 元信息）
 * - POST /api/v1/ai/reports/{id}/share     （Mock：返回短 token）
 */

import { get, post } from './client';
import type {
  AiDownloadResp,
  AiEvaluationReport,
  AiShareResp,
} from '@/types/evaluation';

export const evaluationApi = {
  getReport(reportId: number) {
    return get<AiEvaluationReport>(`/ai/reports/${reportId}`);
  },

  getLatestByCandidate(candidateId: number) {
    return get<AiEvaluationReport>(`/candidates/${candidateId}/evaluation-report`);
  },

  download(reportId: number) {
    return post<AiDownloadResp>(`/ai/reports/${reportId}/download`);
  },

  share(reportId: number, ttlHours = 24) {
    return post<AiShareResp, { ttlHours: number }>(
      `/ai/reports/${reportId}/share`,
      { ttlHours },
    );
  },
};