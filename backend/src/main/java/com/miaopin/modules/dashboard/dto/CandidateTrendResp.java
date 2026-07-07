package com.miaopin.modules.dashboard.dto;

import java.time.LocalDate;

/** 候选人每日新增趋势。Phase 2C，按 PLAN §10.2。 */
public record CandidateTrendResp(LocalDate date, long count) {}
