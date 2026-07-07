package com.miaopin.modules.candidate.converter;

import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.CandidateInterviewStatusEnum;
import com.miaopin.common.enums.CandidateSourceEnum;
import com.miaopin.common.enums.PoolStatusEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.candidate.dto.CandidateCreateRequest;
import com.miaopin.modules.candidate.dto.CandidateDetailResponse;
import com.miaopin.modules.candidate.dto.CandidateResponse;
import com.miaopin.modules.candidate.dto.CandidateUpdateRequest;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.job.entity.JobEntity;

/** Candidate DTO ↔ Entity 映射工具。Phase 2C */
public final class CandidateConverter {

    private CandidateConverter() {}

    public static CandidateEntity toEntity(CandidateCreateRequest req, JobEntity targetJob) {
        CandidateEntity e = new CandidateEntity();
        e.setName(req.getName());
        e.setContact(req.getContact());
        if (targetJob != null) {
            e.setTargetJobId(targetJob.getId());
            e.setAppliedJobName(targetJob.getName());
        }
        e.setSource(req.getSource() == null
                ? CandidateSourceEnum.IMPORT
                : CandidateSourceEnum.of(req.getSource()));
        String status = req.getStatus() == null
                ? CandidateInterviewStatusEnum.TO_SCREEN.getCode()
                : req.getStatus();
        e.setInterviewStatus(CandidateInterviewStatusEnum.of(status));
        e.setPoolStatus(PoolStatusEnum.NOT_IN_POOL);
        e.setResumeVersion(1);
        return e;
    }

    public static void updateEntity(CandidateUpdateRequest req, CandidateEntity e, JobEntity targetJob) {
        if (req.getName() != null) e.setName(req.getName());
        if (req.getContact() != null) e.setContact(req.getContact());
        if (req.getTargetJobId() != null) {
            if (targetJob == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "目标岗位不存在: id=" + req.getTargetJobId());
            }
            e.setTargetJobId(targetJob.getId());
            e.setAppliedJobName(targetJob.getName());
        }
        if (req.getSource() != null) e.setSource(CandidateSourceEnum.of(req.getSource()));
        if (req.getEvaluationGrade() != null) {
            e.setGrade(req.getEvaluationGrade().isBlank() ? null : AiGradeEnum.of(req.getEvaluationGrade()));
        }
    }

    public static CandidateResponse toResponse(CandidateEntity e) {
        return new CandidateResponse(
                e.getId(),
                e.getName(),
                e.getContact(),
                e.getSource().getCode(),
                e.getTargetJobId(),
                e.getAppliedJobName(),
                e.getInterviewStatus().getCode(),
                e.getPoolStatus().getCode(),
                e.getGrade() == null ? null : e.getGrade().getCode(),
                e.getResumeVersion(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    public static CandidateDetailResponse toDetailResponse(CandidateEntity e) {
        return new CandidateDetailResponse(
                e.getId(),
                e.getName(),
                e.getContact(),
                e.getSource().getCode(),
                e.getTargetJobId(),
                e.getAppliedJobName(),
                e.getLatestResumeId(),
                e.getResumeVersion(),
                e.getInterviewStatus().getCode(),
                e.getPoolStatus().getCode(),
                e.getGrade() == null ? null : e.getGrade().getCode(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
