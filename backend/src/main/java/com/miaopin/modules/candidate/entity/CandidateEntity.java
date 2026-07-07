package com.miaopin.modules.candidate.entity;

import com.miaopin.common.entity.BaseEntity;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.CandidateInterviewStatusEnum;
import com.miaopin.common.enums.CandidateSourceEnum;
import com.miaopin.common.enums.PoolStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** 候选人。PLAN §8.3 miaopin_candidate */
@Getter
@Setter
@Entity
@Table(name = "miaopin_candidate")
public class CandidateEntity extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CandidateSourceEnum source;

    @Column(name = "target_job_id")
    private Long targetJobId;

    @Column(name = "applied_job_name", length = 100)
    private String appliedJobName;

    @Column(name = "latest_resume_id")
    private Long latestResumeId;

    @Column(name = "resume_version", nullable = false)
    private Integer resumeVersion = 1;

    @Column(length = 100)
    private String contact;

    @Enumerated(EnumType.STRING)
    @Column(name = "interview_status", nullable = false, length = 20)
    private CandidateInterviewStatusEnum interviewStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "pool_status", nullable = false, length = 20)
    private PoolStatusEnum poolStatus;

    @Enumerated(EnumType.STRING)
    @Column(length = 2)
    private AiGradeEnum grade;
}
