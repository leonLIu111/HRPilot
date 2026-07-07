package com.miaopin.modules.job.service.impl;

import com.miaopin.common.api.BatchIdsReq;
import com.miaopin.common.api.PageR;
import com.miaopin.common.entity.BaseEntity;
import com.miaopin.common.enums.JobStatusEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.job.converter.JobConverter;
import com.miaopin.modules.job.dto.JobCreateRequest;
import com.miaopin.modules.job.dto.JobDetailResponse;
import com.miaopin.modules.job.dto.JobQueryRequest;
import com.miaopin.modules.job.dto.JobResponse;
import com.miaopin.modules.job.dto.JobStatusUpdateRequest;
import com.miaopin.modules.job.dto.JobUpdateRequest;
import com.miaopin.modules.job.entity.JobEntity;
import com.miaopin.modules.job.repository.JobRepository;
import com.miaopin.modules.job.service.JobService;
import com.miaopin.modules.job_ai_tag.entity.JobAiTagEntity;
import com.miaopin.modules.job_ai_tag.repository.JobAiTagRepository;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobAiTagRepository jobAiTagRepository;

    @Override
    public PageR<JobResponse> list(JobQueryRequest query) {
        int pageNum = query.getPageNum() == null ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null ? 20 : query.getPageSize();

        Specification<JobEntity> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("deleted"), false));
            if (StringUtils.hasText(query.getKeyword())) {
                ps.add(cb.like(root.get("name"), "%" + query.getKeyword() + "%"));
            }
            if (StringUtils.hasText(query.getRecruitmentType())) {
                ps.add(cb.equal(root.get("recruitType"),
                        com.miaopin.common.enums.RecruitTypeEnum.of(query.getRecruitmentType())));
            }
            if (StringUtils.hasText(query.getJobCategory())) {
                ps.add(cb.equal(root.get("category"),
                        com.miaopin.common.enums.JobCategoryEnum.of(query.getJobCategory())));
            }
            if (StringUtils.hasText(query.getStatus())) {
                String normalized = "RECRUITING".equalsIgnoreCase(query.getStatus())
                        ? JobStatusEnum.IN_PROGRESS.getCode() : query.getStatus();
                ps.add(cb.equal(root.get("status"), JobStatusEnum.of(normalized)));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };

        Page<JobEntity> page = jobRepository.findAll(spec,
                PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "id")));
        // 批量取 tagCount，Phase 5 表格列需求；避免 N+1
        Map<Long, Long> tagCountMap = fetchTagCountMap(page.getContent());
        return PageR.from(page, e -> JobConverter.toResponse(e, tagCountMap.getOrDefault(e.getId(), 0L)));
    }

    private Map<Long, Long> fetchTagCountMap(List<JobEntity> entities) {
        if (entities.isEmpty()) return Map.of();
        List<Long> ids = entities.stream().map(BaseEntity::getId).toList();
        Map<Long, Long> map = new HashMap<>();
        for (Object[] row : jobAiTagRepository.countByJobIds(ids)) {
            map.put((Long) row[0], ((Number) row[1]).longValue());
        }
        return map;
    }

    @Override
    public JobDetailResponse getDetail(Long id) {
        JobEntity e = mustGet(id);
        List<JobAiTagEntity> tags = jobAiTagRepository.findByJobId(id);
        return JobConverter.toDetailResponse(e, tags);
    }

    @Override
    @Transactional
    public JobDetailResponse create(JobCreateRequest request) {
        JobEntity e = JobConverter.toEntity(request);
        JobEntity saved = jobRepository.save(e);

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            List<JobAiTagEntity> tagEntities = request.getTags().stream()
                    .map(req -> JobConverter.toTagEntity(saved.getId(), req))
                    .toList();
            jobAiTagRepository.saveAll(tagEntities);
        }

        return JobConverter.toDetailResponse(saved,
                jobAiTagRepository.findByJobId(saved.getId()));
    }

    @Override
    @Transactional
    public JobDetailResponse update(Long id, JobUpdateRequest request) {
        JobEntity e = mustGet(id);
        JobConverter.updateEntity(request, e);
        JobEntity saved = jobRepository.save(e);

        if (request.getTags() != null) {
            jobAiTagRepository.deleteByJobId(id);
            if (!request.getTags().isEmpty()) {
                List<JobAiTagEntity> tagEntities = request.getTags().stream()
                        .map(req -> JobConverter.toTagEntity(id, req))
                        .toList();
                jobAiTagRepository.saveAll(tagEntities);
            }
        }
        return JobConverter.toDetailResponse(saved,
                jobAiTagRepository.findByJobId(id));
    }

    @Override
    @Transactional
    public void updateStatus(Long id, JobStatusUpdateRequest request) {
        JobEntity e = mustGet(id);
        String normalized = "RECRUITING".equalsIgnoreCase(request.getStatus())
                ? JobStatusEnum.IN_PROGRESS.getCode() : request.getStatus();
        e.setStatus(JobStatusEnum.of(normalized));
        jobRepository.save(e);
        log.info("Job[{}] status → {}", id, e.getStatus().getCode());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        JobEntity e = mustGet(id);
        e.setDeleted(true);
        jobRepository.save(e);
        log.info("Job[{}] soft-deleted", id);
    }

    @Override
    @Transactional
    public int batchDelete(BatchIdsReq request) {
        int deleted = 0;
        for (Long id : request.getIds()) {
            jobRepository.findById(id).ifPresent(j -> {
                j.setDeleted(true);
                jobRepository.save(j);
            });
            deleted++;
        }
        log.info("Batch soft-delete jobs: ids={} count={}", request.getIds(), deleted);
        return deleted;
    }

    private JobEntity mustGet(Long id) {
        return jobRepository.findById(id)
                .filter(j -> !j.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND, "岗位不存在: id=" + id));
    }
}
