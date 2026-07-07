package com.miaopin.modules.job.entity;

import com.miaopin.common.entity.BaseEntity;
import com.miaopin.common.enums.JobCategoryEnum;
import com.miaopin.common.enums.JobStatusEnum;
import com.miaopin.common.enums.RecruitTypeEnum;
import com.miaopin.common.enums.WorkTypeEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** 岗位。PLAN §8.1 miaopin_job */
@Getter
@Setter
@Entity
@Table(name = "miaopin_job")
public class JobEntity extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "recruit_type", nullable = false, length = 20)
    private RecruitTypeEnum recruitType;

    @Column(length = 20)
    private String education;

    @Column(length = 20)
    private String experience;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobCategoryEnum category;

    @Column(name = "salary_min", nullable = false)
    private Integer salaryMin;

    @Column(name = "salary_max", nullable = false)
    private Integer salaryMax;

    @Column(name = "salary_months", length = 20)
    private String salaryMonths;

    @Column(nullable = false, length = 50)
    private String reason;

    @Column(length = 20)
    private String level;

    @Column(name = "is_key_position", nullable = false)
    private boolean keyPosition = false;

    @Column(name = "hc_count", nullable = false)
    private Integer hcCount;

    @Column(length = 20)
    private String priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatusEnum status;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_type", nullable = false, length = 20)
    private WorkTypeEnum workType;

    @Column(nullable = false, length = 100)
    private String location;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(name = "demand_month", nullable = false, length = 10)
    private String demandMonth;

    @Column(name = "direct_leader", length = 50)
    private String directLeader;

    @Column(length = 50)
    private String recruiter;

    @Column(name = "hrbp_owner", length = 50)
    private String hrbpOwner;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "latest_arrival_date")
    private LocalDate latestArrivalDate;

    @Column(name = "actual_finish_date")
    private LocalDate actualFinishDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirement;

    @Column(length = 500)
    private String remark;
}
