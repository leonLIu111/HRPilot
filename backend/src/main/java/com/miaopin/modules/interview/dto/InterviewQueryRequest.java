package com.miaopin.modules.interview.dto;

import lombok.Data;

/**
 * 面试分页查询条件（Phase 9）。
 * 关键词同时模糊匹配候选人姓名与岗位名称；
 * status 与 entryStatus 接受英文 code（空 = 不过滤）。
 */
@Data
public class InterviewQueryRequest {
    private String candidateName;
    private String jobName;
    /** 面试状态 code：TO_SCHEDULE / IN_PROGRESS / DONE / REJECTED */
    private String status;
    /** 入职状态 code：NOT_OFFERED / OFFERED / PENDING_JOIN / ONBOARDED / GAVE_UP */
    private String entryStatus;
    private Integer pageNum;
    private Integer pageSize;
}