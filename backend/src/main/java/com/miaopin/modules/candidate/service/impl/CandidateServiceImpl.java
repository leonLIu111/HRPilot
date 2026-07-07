package com.miaopin.modules.candidate.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.miaopin.common.api.BatchIdsReq;
import com.miaopin.common.api.PageR;
import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.AiReportStatusEnum;
import com.miaopin.common.enums.CandidateInterviewStatusEnum;
import com.miaopin.common.enums.RiskLevelEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.ai_evaluation_report.entity.AiEvaluationReportEntity;
import com.miaopin.modules.ai_evaluation_report.repository.AiEvaluationReportRepository;
import com.miaopin.modules.ai.service.impl.MockReportComposer;
import com.miaopin.modules.candidate.converter.CandidateConverter;
import com.miaopin.modules.candidate.dto.CandidateCreateRequest;
import com.miaopin.modules.candidate.dto.CandidateDetailResponse;
import com.miaopin.modules.candidate.dto.CandidateQueryRequest;
import com.miaopin.modules.candidate.dto.CandidateResponse;
import com.miaopin.modules.candidate.dto.CandidateStatusUpdateRequest;
import com.miaopin.modules.candidate.dto.CandidateUpdateRequest;
import com.miaopin.modules.candidate.dto.StartEvaluationResp;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.candidate.repository.CandidateRepository;
import com.miaopin.modules.candidate.service.CandidateService;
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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final AiEvaluationReportRepository aiEvaluationReportRepository;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public PageR<CandidateResponse> list(CandidateQueryRequest query) {
        int pageNum = query.getPageNum() == null ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null ? 20 : query.getPageSize();

        Specification<CandidateEntity> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("deleted"), false));
            if (StringUtils.hasText(query.getKeyword())) {
                String kw = "%" + query.getKeyword() + "%";
                ps.add(cb.or(
                        cb.like(root.get("name"), kw),
                        cb.like(cb.coalesce(root.get("contact"), ""), kw)
                ));
            }
            if (StringUtils.hasText(query.getStatus())) {
                ps.add(cb.equal(root.get("interviewStatus"),
                        CandidateInterviewStatusEnum.of(query.getStatus())));
            }
            if (query.getTargetJobId() != null) {
                ps.add(cb.equal(root.get("targetJobId"), query.getTargetJobId()));
            }
            if (StringUtils.hasText(query.getEvaluationGrade())) {
                ps.add(cb.equal(root.get("grade"),
                        com.miaopin.common.enums.AiGradeEnum.of(query.getEvaluationGrade())));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };

        Page<CandidateEntity> page = candidateRepository.findAll(spec,
                PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "id")));
        return PageR.from(page, CandidateConverter::toResponse);
    }

    @Override
    public CandidateDetailResponse getDetail(Long id) {
        return CandidateConverter.toDetailResponse(mustGet(id));
    }

    @Override
    @Transactional
    public CandidateDetailResponse create(CandidateCreateRequest request) {
        JobEntity targetJob = request.getTargetJobId() == null ? null
                : jobRepository.findById(request.getTargetJobId())
                .filter(j -> !j.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND,
                        "目标岗位不存在: id=" + request.getTargetJobId()));
        CandidateEntity e = CandidateConverter.toEntity(request, targetJob);
        return CandidateConverter.toDetailResponse(candidateRepository.save(e));
    }

    @Override
    @Transactional
    public CandidateDetailResponse update(Long id, CandidateUpdateRequest request) {
        CandidateEntity e = mustGet(id);
        JobEntity targetJob = null;
        if (request.getTargetJobId() != null) {
            targetJob = jobRepository.findById(request.getTargetJobId())
                    .filter(j -> !j.isDeleted())
                    .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND,
                            "目标岗位不存在: id=" + request.getTargetJobId()));
        }
        CandidateConverter.updateEntity(request, e, targetJob);
        return CandidateConverter.toDetailResponse(candidateRepository.save(e));
    }

    @Override
    @Transactional
    public void updateStatus(Long id, CandidateStatusUpdateRequest request) {
        CandidateEntity e = mustGet(id);
        e.setInterviewStatus(CandidateInterviewStatusEnum.of(request.getStatus()));
        candidateRepository.save(e);
        log.info("Candidate[{}] status → {}", id, e.getInterviewStatus().getCode());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CandidateEntity e = mustGet(id);
        e.setDeleted(true);
        candidateRepository.save(e);
        log.info("Candidate[{}] soft-deleted", id);
    }

    @Override
    @Transactional
    public int batchDelete(BatchIdsReq request) {
        int n = 0;
        for (Long id : request.getIds()) {
            candidateRepository.findById(id).ifPresent(c -> {
                c.setDeleted(true);
                candidateRepository.save(c);
            });
            n++;
        }
        log.info("Batch soft-delete candidates: ids={} count={}", request.getIds(), n);
        return n;
    }

    @Override
    @Transactional
    public StartEvaluationResp startEvaluation(Long candidateId) {
        CandidateEntity c = mustGet(candidateId);
        if (c.getTargetJobId() == null) {
            throw new BizException(ErrorCode.BIZ_ERROR,
                    "候选人未绑定目标岗位，无法评估: id=" + candidateId);
        }

        long seed = c.getId() ^ c.getTargetJobId();
        AiGradeEnum grade = pickGrade(seed);
        AiConclusionEnum conclusion = pickConclusion(seed);
        RiskLevelEnum risk = pickRisk(seed);
        int score = 50 + (int) (Math.abs(seed) % 41);
        int matchRate = 55 + (int) (Math.abs(seed * 7) % 41);
        int resumeCredibility = 60 + (int) (Math.abs(seed * 13) % 36);

        String reportNo = String.format("REP-%s-%06X",
                LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE),
                (int) (seed & 0xFFFFFF));

        // Phase 8：使用 MockReportComposer 输出富结构化内容
        JobEntity targetJob = jobRepository.findById(c.getTargetJobId()).orElse(null);
        String radarJson = serializeRadar(MockReportComposer.composeRadar(seed));
        String analysisJson = MockReportComposer
                .composeAnalysisJson(c, targetJob, grade, conclusion, risk, seed);

        AiEvaluationReportEntity report = aiEvaluationReportRepository
                .findFirstByCandidateIdAndJobIdOrderByCreatedAtDesc(c.getId(), c.getTargetJobId())
                .orElseGet(AiEvaluationReportEntity::new);
        report.setReportNo(reportNo);
        report.setCandidateId(c.getId());
        report.setJobId(c.getTargetJobId());
        report.setScore(score);
        report.setGrade(grade);
        report.setConclusion(conclusion);
        report.setMatchRate(matchRate);
        report.setResumeCredibility(resumeCredibility);
        report.setRiskLevel(risk);
        report.setRadarJson(radarJson);
        report.setAnalysisJson(analysisJson);
        report.setStatus(AiReportStatusEnum.SUCCESS);
        report.setModelVersion("mock-v1");
        AiEvaluationReportEntity saved = aiEvaluationReportRepository.save(report);

        c.setGrade(grade);
        c.setInterviewStatus(CandidateInterviewStatusEnum.TO_EVALUATE);
        candidateRepository.save(c);

        log.info("Candidate[{}] evaluation done -> report {} score={} grade={}",
                c.getId(), saved.getReportNo(), score, grade);

        return new StartEvaluationResp(
                c.getId(), saved.getId(), saved.getReportNo(),
                grade.getCode(), conclusion.getCode(), score, saved.getModelVersion()
        );
    }

    private AiGradeEnum pickGrade(long seed) {
        int mod = (int) (Math.abs(seed) % 4);
        return switch (mod) {
            case 0 -> AiGradeEnum.A;
            case 1 -> AiGradeEnum.B;
            case 2 -> AiGradeEnum.C;
            default -> AiGradeEnum.D;
        };
    }

    private AiConclusionEnum pickConclusion(long seed) {
        int mod = (int) (Math.abs(seed) % 5);
        return switch (mod) {
            case 0 -> AiConclusionEnum.STRONGLY_RECOMMEND;
            case 1 -> AiConclusionEnum.RECOMMEND;
            case 2 -> AiConclusionEnum.CAUTIOUS_RECOMMEND;
            case 3 -> AiConclusionEnum.NOT_RECOMMEND_YET;
            default -> AiConclusionEnum.NOT_RECOMMEND;
        };
    }

    private RiskLevelEnum pickRisk(long seed) {
        int mod = (int) (Math.abs(seed) % 5);
        return switch (mod) {
            case 0 -> RiskLevelEnum.LOW;
            case 1 -> RiskLevelEnum.LOW_MID;
            case 2 -> RiskLevelEnum.MID;
            case 3 -> RiskLevelEnum.MID_HIGH;
            default -> RiskLevelEnum.HIGH;
        };
    }

    private CandidateEntity mustGet(Long id) {
        return candidateRepository.findById(id)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "候选人不存在: id=" + id));
    }

    private static String serializeRadar(java.util.Map<String, Integer> radar) {
        try {
            return MAPPER.writeValueAsString(radar);
        } catch (JsonProcessingException ex) {
            return "{}";
        }
    }
}
