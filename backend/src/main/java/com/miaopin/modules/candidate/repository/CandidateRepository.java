package com.miaopin.modules.candidate.repository;

import com.miaopin.modules.candidate.entity.CandidateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CandidateRepository extends JpaRepository<CandidateEntity, Long>,
                                             JpaSpecificationExecutor<CandidateEntity> {
}
