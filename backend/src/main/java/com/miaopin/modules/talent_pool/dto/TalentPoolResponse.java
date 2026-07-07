package com.miaopin.modules.talent_pool.dto;

import java.time.Instant;

/**
 * 人才池响应（Phase 9）。
 * 含候选人冗余字段（姓名 / 目标岗位 / AI 等级 / 简历版本），避免前端二次请求。
 */
public record TalentPoolResponse(
        Long id,
        Long candidateId,
        String candidateName,
        Long targetJobId,
        String appliedJobName,
        String aiGrade,
        Integer resumeVersion,
        Long latestResumeId,
        String source,
        Instant enteredAt,
        String remark,
        Instant createdAt
) {}