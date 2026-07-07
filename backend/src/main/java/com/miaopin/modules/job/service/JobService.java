package com.miaopin.modules.job.service;

import com.miaopin.common.api.BatchIdsReq;
import com.miaopin.common.api.PageR;
import com.miaopin.modules.job.dto.JobCreateRequest;
import com.miaopin.modules.job.dto.JobDetailResponse;
import com.miaopin.modules.job.dto.JobQueryRequest;
import com.miaopin.modules.job.dto.JobResponse;
import com.miaopin.modules.job.dto.JobStatusUpdateRequest;
import com.miaopin.modules.job.dto.JobUpdateRequest;

/** Job 业务接口。Phase 2B */
public interface JobService {

    PageR<JobResponse> list(JobQueryRequest query);

    JobDetailResponse getDetail(Long id);

    JobDetailResponse create(JobCreateRequest request);

    JobDetailResponse update(Long id, JobUpdateRequest request);

    void updateStatus(Long id, JobStatusUpdateRequest request);

    void delete(Long id);

    int batchDelete(BatchIdsReq request);
}
