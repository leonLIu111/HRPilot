package com.miaopin.modules.interview.converter;

import com.miaopin.common.enums.CandidateInterviewStatusEnum;
import com.miaopin.common.enums.EntryStatusEnum;
import com.miaopin.common.enums.InterviewStatusEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.interview.dto.InterviewCreateRequest;
import com.miaopin.modules.interview.dto.InterviewResponse;
import com.miaopin.modules.interview.dto.InterviewUpdateRequest;
import com.miaopin.modules.interview.entity.InterviewEntity;
import com.miaopin.modules.job.entity.JobEntity;

/**
 * Interview Entity ↔ DTO 映射工具（Phase 9）。
 * 复用 CandidateInterviewStatusEnum 作为轮次 code。
 */
public final class InterviewConverter {

    private InterviewConverter() {}

    public static InterviewEntity toEntity(InterviewCreateRequest req,
                                            CandidateEntity candidate,
                                            JobEntity job) {
        if (candidate == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "候选人不存在: id=" + req.getCandidateId());
        }
        if (job == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "岗位不存在: id=" + req.getJobId());
        }
        InterviewEntity e = new InterviewEntity();
        e.setCandidateId(candidate.getId());
        e.setJobId(job.getId());
        e.setRound(CandidateInterviewStatusEnum.of(req.getRound()));
        e.setInterviewTime(req.getInterviewTime());
        e.setStatus(req.getStatus() == null
                ? InterviewStatusEnum.TO_SCHEDULE
                : InterviewStatusEnum.of(req.getStatus()));
        e.setInterviewer(req.getInterviewer());
        e.setOfferJoinDate(req.getOfferJoinDate());
        return e;
    }

    public static void updateEntity(InterviewUpdateRequest req, InterviewEntity e) {
        if (req.getRound() != null) {
            e.setRound(CandidateInterviewStatusEnum.of(req.getRound()));
        }
        if (req.getInterviewTime() != null) e.setInterviewTime(req.getInterviewTime());
        if (req.getStatus() != null) e.setStatus(InterviewStatusEnum.of(req.getStatus()));
        if (req.getInterviewer() != null) e.setInterviewer(req.getInterviewer());
        if (req.getOfferJoinDate() != null) e.setOfferJoinDate(req.getOfferJoinDate());
    }

    public static InterviewResponse toResponse(InterviewEntity e,
                                                CandidateEntity candidate,
                                                JobEntity job) {
        return new InterviewResponse(
                e.getId(),
                e.getCandidateId(),
                candidate != null ? candidate.getName() : null,
                e.getJobId(),
                job != null ? job.getName() : null,
                e.getRound() == null ? null : e.getRound().getCode(),
                e.getInterviewTime(),
                e.getStatus() == null ? null : e.getStatus().getCode(),
                e.getOfferJoinDate(),
                e.getEntryStatus() == null ? null : e.getEntryStatus().getCode(),
                e.getActualJoinDate(),
                e.getInterviewer(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    public static EntryStatusEnum parseEntryStatus(String code) {
        if (code == null || code.isBlank()) return null;
        return EntryStatusEnum.of(code);
    }
}