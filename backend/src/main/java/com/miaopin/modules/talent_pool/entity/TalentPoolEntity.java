package com.miaopin.modules.talent_pool.entity;

import com.miaopin.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** 人才池。PLAN §8.7 miaopin_talent_pool */
@Getter
@Setter
@Entity
@Table(
    name = "miaopin_talent_pool",
    indexes = @Index(name = "idx_candidate", columnList = "candidate_id", unique = true)
)
public class TalentPoolEntity extends BaseEntity {

    @Column(name = "candidate_id", nullable = false, unique = true)
    private Long candidateId;

    /** 来源：CANDIDATE / INTERVIEW / AI_POOL */
    @Column(nullable = false, length = 20)
    private String source;

    @Column(name = "entered_at", nullable = false)
    private Instant enteredAt;

    @Column(length = 500)
    private String remark;
}
