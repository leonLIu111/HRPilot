package com.miaopin.modules.dashboard.dto;

/** 部门完成率。Phase 2C，按 PLAN §10.5。 */
public record DepartmentProgressResp(
        String department,
        int totalHc,
        int onboardedHc,
        double rate
) {}
