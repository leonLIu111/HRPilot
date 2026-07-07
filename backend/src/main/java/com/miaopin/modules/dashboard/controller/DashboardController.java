package com.miaopin.modules.dashboard.controller;

import com.miaopin.common.api.R;
import com.miaopin.modules.dashboard.dto.CandidateTrendResp;
import com.miaopin.modules.dashboard.dto.DepartmentProgressResp;
import com.miaopin.modules.dashboard.dto.FunnelResp;
import com.miaopin.modules.dashboard.dto.JobCategoryDistResp;
import com.miaopin.modules.dashboard.dto.OverviewResp;
import com.miaopin.modules.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Dashboard 基础 API（Phase 2C）。前缀 /api/v1/dashboard */
@Tag(name = "Dashboard", description = "数据中心")
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "总览 KPI（PLAN §10.1）")
    @GetMapping("/overview")
    public R<OverviewResp> overview(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return R.ok(dashboardService.overview(defaultStart(startDate), defaultEnd(endDate)));
    }

    @Operation(summary = "候选人新增趋势（PLAN §10.2）")
    @GetMapping("/candidate-trend")
    public R<List<CandidateTrendResp>> candidateTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return R.ok(dashboardService.candidateTrend(defaultStart(startDate), defaultEnd(endDate)));
    }

    @Operation(summary = "岗位类别分布（PLAN §10.4）")
    @GetMapping("/job-category")
    public R<List<JobCategoryDistResp>> jobCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return R.ok(dashboardService.jobCategoryDistribution(defaultStart(startDate), defaultEnd(endDate)));
    }

    @Operation(summary = "招聘漏斗 6 段（PLAN §10.3）")
    @GetMapping("/funnel")
    public R<FunnelResp> funnel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return R.ok(dashboardService.funnel(defaultStart(startDate), defaultEnd(endDate)));
    }

    @Operation(summary = "部门完成率（PLAN §10.5，统计全量）")
    @GetMapping("/department-progress")
    public R<List<DepartmentProgressResp>> departmentProgress() {
        return R.ok(dashboardService.departmentProgress());
    }

    private LocalDate defaultStart(LocalDate v) { return v == null ? LocalDate.of(2026, 1, 1) : v; }
    private LocalDate defaultEnd(LocalDate v) { return v == null ? LocalDate.of(2026, 12, 31) : v; }
}
