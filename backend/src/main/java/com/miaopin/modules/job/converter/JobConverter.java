package com.miaopin.modules.job.converter;

import com.miaopin.common.enums.JobCategoryEnum;
import com.miaopin.common.enums.JobStatusEnum;
import com.miaopin.common.enums.RecruitTypeEnum;
import com.miaopin.common.enums.WorkTypeEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.job.dto.JobAiTagReq;
import com.miaopin.modules.job.dto.JobAiTagResp;
import com.miaopin.modules.job.dto.JobCreateRequest;
import com.miaopin.modules.job.dto.JobDetailResponse;
import com.miaopin.modules.job.dto.JobResponse;
import com.miaopin.modules.job.dto.JobUpdateRequest;
import com.miaopin.modules.job.entity.JobEntity;
import com.miaopin.modules.job_ai_tag.entity.JobAiTagEntity;

import java.time.LocalDate;
import java.util.List;

/** Job DTO ↔ Entity 映射工具。Phase 2B */
public final class JobConverter {

    private JobConverter() {}

    /** status 别名映射：RECRUITING → IN_PROGRESS（兼容用户提示词；待产品确认是否保留别名） */
    private static String normalizeStatus(String code) {
        if ("RECRUITING".equalsIgnoreCase(code)) return JobStatusEnum.IN_PROGRESS.getCode();
        return code;
    }

    public static JobEntity toEntity(JobCreateRequest req) {
        JobEntity e = new JobEntity();
        e.setName(req.getTitle());
        e.setRecruitType(RecruitTypeEnum.of(req.getRecruitmentType()));
        e.setCategory(JobCategoryEnum.of(req.getJobCategory()));
        e.setStatus(JobStatusEnum.of(normalizeStatus(req.getStatus())));
        e.setDepartment(req.getDepartment());
        e.setHcCount(req.getHeadcount());
        e.setSalaryMin(req.getSalaryMin());
        e.setSalaryMax(req.getSalaryMax());
        if (req.getSalaryMin() > req.getSalaryMax()) {
            throw new BizException(ErrorCode.BAD_REQUEST,
                    "salaryMin 必须 <= salaryMax");
        }
        e.setDescription(req.getJobDescription());
        e.setRequirement(req.getJobRequirement());
        e.setReason("新增编制");
        e.setWorkType(WorkTypeEnum.FULL_TIME);
        e.setLocation("未指定");
        e.setDemandMonth(LocalDate.now().toString().substring(0, 7));
        e.setStartDate(LocalDate.now());
        return e;
    }

    public static void updateEntity(JobUpdateRequest req, JobEntity e) {
        if (req.getTitle() != null) e.setName(req.getTitle());
        if (req.getRecruitmentType() != null) e.setRecruitType(RecruitTypeEnum.of(req.getRecruitmentType()));
        if (req.getJobCategory() != null) e.setCategory(JobCategoryEnum.of(req.getJobCategory()));
        if (req.getDepartment() != null) e.setDepartment(req.getDepartment());
        if (req.getHeadcount() != null) e.setHcCount(req.getHeadcount());
        if (req.getSalaryMin() != null) e.setSalaryMin(req.getSalaryMin());
        if (req.getSalaryMax() != null) e.setSalaryMax(req.getSalaryMax());
        if (req.getSalaryMin() != null && req.getSalaryMax() != null
                && req.getSalaryMin() > req.getSalaryMax()) {
            throw new BizException(ErrorCode.BAD_REQUEST,
                    "salaryMin 必须 <= salaryMax");
        }
        if (req.getJobDescription() != null) e.setDescription(req.getJobDescription());
        if (req.getJobRequirement() != null) e.setRequirement(req.getJobRequirement());
    }

    public static JobResponse toResponse(JobEntity e, long tagCount) {
        return new JobResponse(
                e.getId(),
                e.getName(),
                e.getRecruitType().getCode(),
                e.getCategory().getCode(),
                e.getDepartment(),
                e.getHcCount(),
                e.getSalaryMin(),
                e.getSalaryMax(),
                e.getStatus().getCode(),
                e.isKeyPosition(),
                e.getWorkType().getCode(),
                e.getLocation(),
                e.getPriority(),
                e.getRecruiter(),
                e.getStartDate(),
                tagCount,
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    public static JobDetailResponse toDetailResponse(JobEntity e, List<JobAiTagEntity> tags) {
        List<JobAiTagResp> tagList = tags == null ? List.of()
                : tags.stream().map(JobConverter::toTagResp).toList();
        return new JobDetailResponse(
                e.getId(),
                e.getName(),
                e.getRecruitType().getCode(),
                e.getCategory().getCode(),
                e.getDepartment(),
                e.getHcCount(),
                e.getSalaryMin(),
                e.getSalaryMax(),
                e.getDescription(),
                e.getRequirement(),
                e.getStatus().getCode(),
                e.isKeyPosition(),
                e.getWorkType().getCode(),
                e.getLocation(),
                e.getPriority(),
                e.getRecruiter(),
                e.getStartDate(),
                e.getCreatedAt(),
                e.getUpdatedAt(),
                tagList
        );
    }

    public static JobAiTagResp toTagResp(JobAiTagEntity t) {
        return new JobAiTagResp(
                t.getId(),
                t.getGroupType().getCode(),
                t.getTagName(),
                t.getSource().getCode(),
                t.getConfidence()
        );
    }

    public static JobAiTagEntity toTagEntity(Long jobId, JobAiTagReq req) {
        JobAiTagEntity t = new JobAiTagEntity();
        t.setJobId(jobId);
        t.setGroupType(com.miaopin.common.enums.JobAiTagGroupEnum.of(req.getGroupType()));
        t.setTagName(req.getTagName());
        t.setSource(com.miaopin.common.enums.JobAiTagSourceEnum.of(
                req.getSource() == null ? "MANUAL" : req.getSource()));
        t.setConfidence(req.getConfidence());
        return t;
    }
}
