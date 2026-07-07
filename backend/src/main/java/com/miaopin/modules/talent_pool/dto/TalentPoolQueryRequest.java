package com.miaopin.modules.talent_pool.dto;

import lombok.Data;

/**
 * 人才池分页查询（Phase 9）。
 */
@Data
public class TalentPoolQueryRequest {
    private String candidateName;
    /** 岗位名称模糊匹配（可选） */
    private String jobName;
    /** AI 等级 code：A / B / C / D */
    private String aiGrade;
    private Integer pageNum;
    private Integer pageSize;
}