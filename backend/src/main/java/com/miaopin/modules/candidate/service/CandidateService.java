package com.miaopin.modules.candidate.service;

import com.miaopin.common.api.BatchIdsReq;
import com.miaopin.common.api.PageR;
import com.miaopin.modules.candidate.dto.CandidateCreateRequest;
import com.miaopin.modules.candidate.dto.CandidateDetailResponse;
import com.miaopin.modules.candidate.dto.CandidateQueryRequest;
import com.miaopin.modules.candidate.dto.CandidateResponse;
import com.miaopin.modules.candidate.dto.CandidateUpdateRequest;
import com.miaopin.modules.candidate.dto.CandidateStatusUpdateRequest;
import com.miaopin.modules.candidate.dto.StartEvaluationResp;

/** Candidate 业务接口。Phase 2C + Phase 7 */
public interface CandidateService {

    PageR<CandidateResponse> list(CandidateQueryRequest query);

    CandidateDetailResponse getDetail(Long id);

    CandidateDetailResponse create(CandidateCreateRequest request);

    CandidateDetailResponse update(Long id, CandidateUpdateRequest request);

    void updateStatus(Long id, CandidateStatusUpdateRequest request);

    void delete(Long id);

    int batchDelete(BatchIdsReq request);

    /** Phase 7：触发 Mock AI 评估，返回评估摘要（不含完整报告）。 */
    StartEvaluationResp startEvaluation(Long candidateId);
}
