package com.miaopin.modules.dashboard.service;

import com.miaopin.modules.dashboard.dto.CandidateTrendResp;
import com.miaopin.modules.dashboard.dto.DepartmentProgressResp;
import com.miaopin.modules.dashboard.dto.FunnelResp;
import com.miaopin.modules.dashboard.dto.JobCategoryDistResp;
import com.miaopin.modules.dashboard.dto.OverviewResp;

import java.time.LocalDate;
import java.util.List;

/** Dashboard 只读聚合服务。Phase 2C 指标口径按 PLAN §10。 */
public interface DashboardService {

    OverviewResp overview(LocalDate startDate, LocalDate endDate);

    List<CandidateTrendResp> candidateTrend(LocalDate startDate, LocalDate endDate);

    List<JobCategoryDistResp> jobCategoryDistribution(LocalDate startDate, LocalDate endDate);

    FunnelResp funnel(LocalDate startDate, LocalDate endDate);

    List<DepartmentProgressResp> departmentProgress();
}
