package com.miaopin.modules.dashboard.dto;

/** 招聘漏斗 6 段。Phase 2C，按 PLAN §10.3。 */
public record FunnelResp(
        long applied,
        long screened,
        long firstRound,
        long secondRound,
        long offered,
        long onboarded
) {}
