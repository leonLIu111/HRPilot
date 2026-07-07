package com.miaopin.modules.resume_file.entity;

import com.miaopin.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** 简历文件。PLAN §8.4 miaopin_resume_file */
@Getter
@Setter
@Entity
@Table(
    name = "miaopin_resume_file",
    indexes = @Index(name = "idx_candidate", columnList = "candidate_id")
)
public class ResumeFileEntity extends BaseEntity {

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "file_name", nullable = false, length = 200)
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "file_type", nullable = false, length = 10)
    private String fileType;

    @Column(name = "parsed_text", columnDefinition = "TEXT")
    private String parsedText;

    @Column(name = "upload_time", nullable = false)
    private java.time.Instant uploadTime;
}
