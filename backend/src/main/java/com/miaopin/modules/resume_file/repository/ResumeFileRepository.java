package com.miaopin.modules.resume_file.repository;

import com.miaopin.modules.resume_file.entity.ResumeFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResumeFileRepository extends JpaRepository<ResumeFileEntity, Long> {
}
