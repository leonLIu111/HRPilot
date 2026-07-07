package com.miaopin.modules.talent_pool.service;

import com.miaopin.common.api.PageR;
import com.miaopin.modules.talent_pool.dto.TalentPoolQueryRequest;
import com.miaopin.modules.talent_pool.dto.TalentPoolResponse;

/**
 * 人才池业务接口（Phase 9）。
 * 入口：候选人移入 / 面试流转 / AI 报告入库。
 */
public interface TalentPoolService {

    PageR<TalentPoolResponse> list(TalentPoolQueryRequest query);

    TalentPoolResponse getDetail(Long id);

    /** 从候选人移入人才池（一人一条）。 */
    TalentPoolResponse addFromCandidate(Long candidateId, String remark);

    void delete(Long id);
}