package com.miaopin.modules.job_ai_tag.entity;

import com.miaopin.common.entity.BaseEntity;
import com.miaopin.common.enums.JobAiTagGroupEnum;
import com.miaopin.common.enums.JobAiTagSourceEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** 岗位 AI 标签。PLAN §8.2 miaopin_job_ai_tag */
@Getter
@Setter
@Entity
@Table(
    name = "miaopin_job_ai_tag",
    uniqueConstraints = @UniqueConstraint(name = "uk_job_group_tag",
                                          columnNames = {"job_id", "group_type", "tag_name"}),
    indexes = @Index(name = "idx_job_group", columnList = "job_id, group_type")
)
public class JobAiTagEntity extends BaseEntity {

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Enumerated(EnumType.STRING)
    @Column(name = "group_type", nullable = false, length = 20)
    private JobAiTagGroupEnum groupType;

    @Column(name = "tag_name", nullable = false, length = 50)
    private String tagName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobAiTagSourceEnum source;

    @Column(precision = 3, scale = 2)
    private BigDecimal confidence;
}
