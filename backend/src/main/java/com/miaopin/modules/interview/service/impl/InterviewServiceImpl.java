package com.miaopin.modules.interview.service.impl;

import com.miaopin.common.api.PageR;
import com.miaopin.common.enums.CandidateInterviewStatusEnum;
import com.miaopin.common.enums.EntryStatusEnum;
import com.miaopin.common.enums.InterviewStatusEnum;
import com.miaopin.common.enums.PoolStatusEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.candidate.repository.CandidateRepository;
import com.miaopin.modules.interview.converter.InterviewConverter;
import com.miaopin.modules.interview.dto.InterviewCreateRequest;
import com.miaopin.modules.interview.dto.InterviewOnboardingPatchRequest;
import com.miaopin.modules.interview.dto.InterviewQueryRequest;
import com.miaopin.modules.interview.dto.InterviewResponse;
import com.miaopin.modules.interview.dto.InterviewStatusPatchRequest;
import com.miaopin.modules.interview.dto.InterviewUpdateRequest;
import com.miaopin.modules.interview.entity.InterviewEntity;
import com.miaopin.modules.interview.repository.InterviewRepository;
import com.miaopin.modules.interview.service.InterviewService;
import com.miaopin.modules.job.entity.JobEntity;
import com.miaopin.modules.job.repository.JobRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Interview Service 实现（Phase 9）。
 *
 * 状态联动（受 PLAN §10.6 端到端约束）：
 * - interview.status = DONE + entry_status = OFFERED → 候选人主状态 = OFFER
 * - entry_status = ONBOARDED                       → 候选人主状态 = ONBOARDED + PoolStatus = IN_POOL
 * - entry_status = GAVE_UP                         → 候选人主状态 = REJECTED
 *
 * 联动只在本表 PATCH 时触发，不在批量回填里触发，避免历史数据被误改。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;

    @Override
    @Transactional(readOnly = true)
    public PageR<InterviewResponse> list(InterviewQueryRequest query) {
        int pageNum = query.getPageNum() == null ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null ? 20 : query.getPageSize();

        Specification<InterviewEntity> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("deleted"), false));
            if (StringUtils.hasText(query.getCandidateName())) {
                String kw = "%" + query.getCandidateName() + "%";
                var sub = cq.subquery(Long.class);
                var cRoot = sub.from(CandidateEntity.class);
                sub.select(cRoot.get("id"))
                        .where(cb.and(
                                cb.like(cRoot.get("name"), kw),
                                cb.equal(cRoot.get("id"), root.get("candidateId"))
                        ));
                ps.add(cb.exists(sub));
            }
            if (StringUtils.hasText(query.getJobName())) {
                String kw = "%" + query.getJobName() + "%";
                var sub = cq.subquery(Long.class);
                var jRoot = sub.from(JobEntity.class);
                sub.select(jRoot.get("id"))
                        .where(cb.and(
                                cb.like(jRoot.get("name"), kw),
                                cb.equal(jRoot.get("id"), root.get("jobId"))
                        ));
                ps.add(cb.exists(sub));
            }
            if (StringUtils.hasText(query.getStatus())) {
                ps.add(cb.equal(root.get("status"), InterviewStatusEnum.of(query.getStatus())));
            }
            if (StringUtils.hasText(query.getEntryStatus())) {
                ps.add(cb.equal(root.get("entryStatus"), EntryStatusEnum.of(query.getEntryStatus())));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };

        Page<InterviewEntity> page = interviewRepository.findAll(spec,
                PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "interviewTime")));
        return PageR.from(page, e -> {
            CandidateEntity c = candidateRepository.findById(e.getCandidateId()).orElse(null);
            JobEntity j = jobRepository.findById(e.getJobId()).orElse(null);
            return InterviewConverter.toResponse(e, c, j);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewResponse getDetail(Long id) {
        InterviewEntity e = mustGet(id);
        CandidateEntity c = candidateRepository.findById(e.getCandidateId()).orElse(null);
        JobEntity j = jobRepository.findById(e.getJobId()).orElse(null);
        return InterviewConverter.toResponse(e, c, j);
    }

    @Override
    @Transactional
    public InterviewResponse create(InterviewCreateRequest request) {
        CandidateEntity candidate = mustGetCandidate(request.getCandidateId());
        JobEntity job = mustGetJob(request.getJobId());
        InterviewEntity e = InterviewConverter.toEntity(request, candidate, job);
        syncCandidateInterviewStatus(candidate, e.getRound(), null);
        InterviewEntity saved = interviewRepository.save(e);
        candidateRepository.save(candidate);
        log.info("Created interview id={} candidateId={} jobId={} round={}",
                saved.getId(), saved.getCandidateId(), saved.getJobId(), saved.getRound());
        return InterviewConverter.toResponse(saved, candidate, job);
    }

    @Override
    @Transactional
    public InterviewResponse update(Long id, InterviewUpdateRequest request) {
        InterviewEntity e = mustGet(id);
        CandidateEntity candidate = candidateRepository.findById(e.getCandidateId()).orElse(null);
        JobEntity job = jobRepository.findById(e.getJobId()).orElse(null);
        InterviewConverter.updateEntity(request, e);
        InterviewEntity saved = interviewRepository.save(e);
        if (candidate != null && e.getRound() != null) {
            syncCandidateInterviewStatus(candidate, e.getRound(), null);
            candidateRepository.save(candidate);
        }
        return InterviewConverter.toResponse(saved, candidate, job);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, InterviewStatusPatchRequest request) {
        InterviewEntity e = mustGet(id);
        InterviewStatusEnum newStatus = InterviewStatusEnum.of(request.getStatus());
        e.setStatus(newStatus);
        interviewRepository.save(e);
        CandidateEntity candidate = candidateRepository.findById(e.getCandidateId()).orElse(null);
        if (candidate != null) {
            syncCandidateInterviewStatus(candidate, e.getRound(), newStatus);
            candidateRepository.save(candidate);
        }
        log.info("Interview[{}] status → {}", id, newStatus.getCode());
    }

    @Override
    @Transactional
    public void updateOnboarding(Long id, InterviewOnboardingPatchRequest request) {
        InterviewEntity e = mustGet(id);
        EntryStatusEnum newEntry = InterviewConverter.parseEntryStatus(request.getEntryStatus());
        e.setEntryStatus(newEntry);
        if (request.getOfferJoinDate() != null) e.setOfferJoinDate(request.getOfferJoinDate());
        if (request.getActualJoinDate() != null) e.setActualJoinDate(request.getActualJoinDate());
        interviewRepository.save(e);

        CandidateEntity candidate = candidateRepository.findById(e.getCandidateId()).orElse(null);
        if (candidate != null) {
            syncCandidateByEntry(candidate, newEntry);
            candidateRepository.save(candidate);
        }
        log.info("Interview[{}] entryStatus → {} actualJoin={}",
                id, newEntry == null ? "null" : newEntry.getCode(), request.getActualJoinDate());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        InterviewEntity e = mustGet(id);
        e.setDeleted(true);
        interviewRepository.save(e);
        log.info("Interview[{}] soft-deleted", id);
    }

    /* ----------------- helpers ----------------- */

    private InterviewEntity mustGet(Long id) {
        return interviewRepository.findById(id)
                .filter(e -> !e.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "面试记录不存在: id=" + id));
    }

    private CandidateEntity mustGetCandidate(Long id) {
        return candidateRepository.findById(id)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "候选人不存在: id=" + id));
    }

    private JobEntity mustGetJob(Long id) {
        return jobRepository.findById(id)
                .filter(j -> !j.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "岗位不存在: id=" + id));
    }

    /**
     * 面试 status / round → 候选人主状态。
     */
    private void syncCandidateInterviewStatus(CandidateEntity candidate,
                                               CandidateInterviewStatusEnum round,
                                               InterviewStatusEnum interviewStatus) {
        CandidateInterviewStatusEnum target;
        if (interviewStatus == InterviewStatusEnum.REJECTED) {
            target = CandidateInterviewStatusEnum.REJECTED;
        } else if (interviewStatus == InterviewStatusEnum.DONE) {
            target = CandidateInterviewStatusEnum.OFFER;
        } else if (round != null) {
            target = round;
        } else {
            return;
        }
        candidate.setInterviewStatus(target);
    }

    /**
     * 入职状态 → 候选人主状态 + 人才池状态。
     */
    private void syncCandidateByEntry(CandidateEntity candidate, EntryStatusEnum entry) {
        if (entry == null) return;
        switch (entry) {
            case OFFERED, PENDING_JOIN -> candidate.setInterviewStatus(CandidateInterviewStatusEnum.OFFER);
            case ONBOARDED -> {
                candidate.setInterviewStatus(CandidateInterviewStatusEnum.ONBOARDED);
                candidate.setPoolStatus(PoolStatusEnum.IN_POOL);
            }
            case GAVE_UP -> candidate.setInterviewStatus(CandidateInterviewStatusEnum.REJECTED);
            default -> { /* NOT_OFFERED 不联动 */ }
        }
    }
}