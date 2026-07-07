package com.miaopin.modules.job_ai_tag.repository;

import com.miaopin.modules.job_ai_tag.entity.JobAiTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface JobAiTagRepository extends JpaRepository<JobAiTagEntity, Long> {

    List<JobAiTagEntity> findByJobId(Long jobId);

    long deleteByJobId(Long jobId);

    @Query("SELECT t.jobId, COUNT(t) FROM JobAiTagEntity t " +
           "WHERE t.jobId IN :jobIds GROUP BY t.jobId")
    List<Object[]> countByJobIds(@Param("jobIds") Collection<Long> jobIds);
}
