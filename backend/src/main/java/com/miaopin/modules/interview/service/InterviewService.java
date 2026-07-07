package com.miaopin.modules.interview.service;

import com.miaopin.common.api.PageR;
import com.miaopin.modules.interview.dto.InterviewCreateRequest;
import com.miaopin.modules.interview.dto.InterviewOnboardingPatchRequest;
import com.miaopin.modules.interview.dto.InterviewQueryRequest;
import com.miaopin.modules.interview.dto.InterviewResponse;
import com.miaopin.modules.interview.dto.InterviewStatusPatchRequest;
import com.miaopin.modules.interview.dto.InterviewUpdateRequest;

/**
 * Interview 业务接口（Phase 9）。
 * 状态联动：
 * - status = DONE + entry_status = OFFERED → 候选人主状态 = OFFER
 * - entryStatus = ONBOARDED              → 候选人主状态 = ONBOARDED + 池状态 = IN_POOL
 */
public interface InterviewService {

    PageR<InterviewResponse> list(InterviewQueryRequest query);

    InterviewResponse getDetail(Long id);

    InterviewResponse create(InterviewCreateRequest request);

    InterviewResponse update(Long id, InterviewUpdateRequest request);

    void updateStatus(Long id, InterviewStatusPatchRequest request);

    void updateOnboarding(Long id, InterviewOnboardingPatchRequest request);

    void delete(Long id);
}