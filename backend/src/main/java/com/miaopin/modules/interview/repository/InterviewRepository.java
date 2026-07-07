package com.miaopin.modules.interview.repository;

import com.miaopin.modules.interview.entity.InterviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewRepository
        extends JpaRepository<InterviewEntity, Long>,
                JpaSpecificationExecutor<InterviewEntity> {

    /** Phase 9：候选人最近 N 条面试（按时间倒序），用于候选人详情/时间线。 */
    List<InterviewEntity> findTop20ByCandidateIdOrderByInterviewTimeDesc(Long candidateId);
}
