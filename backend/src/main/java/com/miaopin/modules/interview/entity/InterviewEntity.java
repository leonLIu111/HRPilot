package com.miaopin.modules.interview.entity;

import com.miaopin.common.entity.BaseEntity;
import com.miaopin.common.enums.EntryStatusEnum;
import com.miaopin.common.enums.InterviewStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 面试。PLAN §8.6 miaopin_interview */
@Getter
@Setter
@Entity
@Table(
    name = "miaopin_interview",
    indexes = {
        @Index(name = "idx_candidate", columnList = "candidate_id"),
        @Index(name = "idx_job", columnList = "job_id")
    }
)
public class InterviewEntity extends BaseEntity {

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    /** 轮次：复用 CandidateInterviewStatusEnum 的 FIRST_ROUND/SECOND_ROUND/THIRD_ROUND */
    @Column(name = "round_code", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private com.miaopin.common.enums.CandidateInterviewStatusEnum round;

    @Column(name = "interview_time", nullable = false)
    private LocalDateTime interviewTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InterviewStatusEnum status;

    @Column(name = "offer_join_date")
    private LocalDate offerJoinDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_status", length = 20)
    private EntryStatusEnum entryStatus;

    @Column(name = "actual_join_date")
    private LocalDate actualJoinDate;

    @Column(length = 50)
    private String interviewer;
}
