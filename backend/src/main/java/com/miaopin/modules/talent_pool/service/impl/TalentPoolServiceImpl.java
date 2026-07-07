package com.miaopin.modules.talent_pool.service.impl;

import com.miaopin.common.api.PageR;
import com.miaopin.common.enums.PoolStatusEnum;
import com.miaopin.common.enums.TalentPoolSourceEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.candidate.repository.CandidateRepository;
import com.miaopin.modules.talent_pool.converter.TalentPoolConverter;
import com.miaopin.modules.talent_pool.dto.TalentPoolQueryRequest;
import com.miaopin.modules.talent_pool.dto.TalentPoolResponse;
import com.miaopin.modules.talent_pool.entity.TalentPoolEntity;
import com.miaopin.modules.talent_pool.repository.TalentPoolRepository;
import com.miaopin.modules.talent_pool.service.TalentPoolService;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 人才池 Service 实现（Phase 9）。
 * 关键规则：
 * - 一候选人一条记录（DB UNIQUE 约束 + Repository.findByCandidateId）
 * - 移入时同步候选人.pool_status = IN_POOL
 * - 软删时同步候选人.pool_status = NOT_IN_POOL
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TalentPoolServiceImpl implements TalentPoolService {

    private final TalentPoolRepository talentPoolRepository;
    private final CandidateRepository candidateRepository;

    @Override
    @Transactional(readOnly = true)
    public PageR<TalentPoolResponse> list(TalentPoolQueryRequest query) {
        int pageNum = query.getPageNum() == null ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null ? 20 : query.getPageSize();

        Specification<TalentPoolEntity> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("deleted"), false));
            if (StringUtils.hasText(query.getCandidateName())
                    || StringUtils.hasText(query.getJobName())
                    || StringUtils.hasText(query.getAiGrade())) {
                var sub = cq.subquery(Long.class);
                var cRoot = sub.from(CandidateEntity.class);
                List<Predicate> subPs = new ArrayList<>();
                subPs.add(cb.equal(cRoot.get("id"), root.get("candidateId")));
                if (StringUtils.hasText(query.getCandidateName())) {
                    subPs.add(cb.like(cRoot.get("name"), "%" + query.getCandidateName() + "%"));
                }
                if (StringUtils.hasText(query.getJobName())) {
                    subPs.add(cb.like(cRoot.get("appliedJobName"), "%" + query.getJobName() + "%"));
                }
                if (StringUtils.hasText(query.getAiGrade())) {
                    subPs.add(cb.equal(cRoot.get("grade"),
                            com.miaopin.common.enums.AiGradeEnum.of(query.getAiGrade())));
                }
                sub.select(cRoot.get("id")).where(cb.and(subPs.toArray(new Predicate[0])));
                ps.add(cb.exists(sub));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };

        Page<TalentPoolEntity> page = talentPoolRepository.findAll(spec,
                PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "enteredAt")));
        return PageR.from(page, e -> {
            CandidateEntity c = candidateRepository.findById(e.getCandidateId()).orElse(null);
            return TalentPoolConverter.toResponse(e, c);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public TalentPoolResponse getDetail(Long id) {
        TalentPoolEntity e = mustGet(id);
        CandidateEntity c = candidateRepository.findById(e.getCandidateId()).orElse(null);
        return TalentPoolConverter.toResponse(e, c);
    }

    @Override
    @Transactional
    public TalentPoolResponse addFromCandidate(Long candidateId, String remark) {
        CandidateEntity candidate = candidateRepository.findById(candidateId)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND,
                        "候选人不存在: id=" + candidateId));

        // 已存在则直接返回（避免 UNIQUE 冲突）
        TalentPoolEntity existing = talentPoolRepository.findByCandidateId(candidateId)
                .filter(t -> !t.isDeleted())
                .orElse(null);
        if (existing != null) {
            log.info("Candidate[{}] already in talent pool (id={}); skip insert",
                    candidateId, existing.getId());
            return TalentPoolConverter.toResponse(existing, candidate);
        }

        TalentPoolEntity e = new TalentPoolEntity();
        e.setCandidateId(candidateId);
        e.setSource(TalentPoolSourceEnum.CANDIDATE.getCode());
        e.setEnteredAt(Instant.now());
        if (remark != null && !remark.isBlank()) e.setRemark(remark);
        TalentPoolEntity saved = talentPoolRepository.save(e);

        candidate.setPoolStatus(PoolStatusEnum.IN_POOL);
        candidateRepository.save(candidate);

        log.info("Candidate[{}] added to talent pool (id={}) source=CANDIDATE",
                candidateId, saved.getId());
        return TalentPoolConverter.toResponse(saved, candidate);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TalentPoolEntity e = mustGet(id);
        e.setDeleted(true);
        talentPoolRepository.save(e);

        CandidateEntity candidate = candidateRepository.findById(e.getCandidateId()).orElse(null);
        if (candidate != null) {
            candidate.setPoolStatus(PoolStatusEnum.NOT_IN_POOL);
            candidateRepository.save(candidate);
        }
        log.info("TalentPool[{}] soft-deleted; candidate[{}] pool_status → NOT_IN_POOL",
                id, e.getCandidateId());
    }

    private TalentPoolEntity mustGet(Long id) {
        return talentPoolRepository.findById(id)
                .filter(e -> !e.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "人才池记录不存在: id=" + id));
    }
}