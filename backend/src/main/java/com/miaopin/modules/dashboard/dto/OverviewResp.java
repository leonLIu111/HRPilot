package com.miaopin.modules.dashboard.dto;

/** Dashboard 总览 KPI。Phase 2C，字段稳定，按 PLAN §10.1。 */
public record OverviewResp(
        long talentPoolTotal,
        long interviewCount,
        long offerJobCount,
        long onboardedCount,
        double hireCompletionRate,
        double keyHireCompletionRate,
        double arrivalRate,
        double hireConversionRate
) {}
