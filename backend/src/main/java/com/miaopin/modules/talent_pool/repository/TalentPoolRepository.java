package com.miaopin.modules.talent_pool.repository;

import com.miaopin.modules.talent_pool.entity.TalentPoolEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TalentPoolRepository
        extends JpaRepository<TalentPoolEntity, Long>,
                JpaSpecificationExecutor<TalentPoolEntity> {

    /** Phase 9：按 candidateId 取人才池记录（用于「已在库」校验）。 */
    Optional<TalentPoolEntity> findByCandidateId(Long candidateId);
}
