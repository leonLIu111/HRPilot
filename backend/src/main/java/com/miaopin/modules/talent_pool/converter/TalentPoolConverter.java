package com.miaopin.modules.talent_pool.converter;

import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.talent_pool.dto.TalentPoolResponse;
import com.miaopin.modules.talent_pool.entity.TalentPoolEntity;

/**
 * TalentPool Entity → Resp 转换（Phase 9）。
 */
public final class TalentPoolConverter {

    private TalentPoolConverter() {}

    public static TalentPoolResponse toResponse(TalentPoolEntity e, CandidateEntity candidate) {
        return new TalentPoolResponse(
                e.getId(),
                e.getCandidateId(),
                candidate != null ? candidate.getName() : null,
                candidate != null ? candidate.getTargetJobId() : null,
                candidate != null ? candidate.getAppliedJobName() : null,
                candidate != null && candidate.getGrade() != null
                        ? candidate.getGrade().getCode() : null,
                candidate != null ? candidate.getResumeVersion() : null,
                candidate != null ? candidate.getLatestResumeId() : null,
                e.getSource(),
                e.getEnteredAt(),
                e.getRemark(),
                e.getCreatedAt()
        );
    }
}