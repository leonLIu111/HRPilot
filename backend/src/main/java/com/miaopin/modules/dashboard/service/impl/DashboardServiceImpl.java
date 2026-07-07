package com.miaopin.modules.dashboard.service.impl;

import com.miaopin.modules.dashboard.dto.CandidateTrendResp;
import com.miaopin.modules.dashboard.dto.DepartmentProgressResp;
import com.miaopin.modules.dashboard.dto.FunnelResp;
import com.miaopin.modules.dashboard.dto.JobCategoryDistResp;
import com.miaopin.modules.dashboard.dto.OverviewResp;
import com.miaopin.modules.dashboard.service.DashboardService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard 指标口径实现（按 PLAN §10）。
 * 第一版基于 H2 schema 与 Phase 2A 初始化数据，全部走真实 SQL。
 * 字段名稳定，前端可直接消费。后续切到物化视图只改本类。
 */
@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {

    @PersistenceContext
    private EntityManager em;

    @Override
    public OverviewResp overview(LocalDate startDate, LocalDate endDate) {
        Long talentPoolTotal = scalarLong(
                "SELECT COUNT(*) FROM miaopin_talent_pool " +
                "WHERE entered_at BETWEEN :s AND :e", startDate, endDate);

        Long interviewCount = scalarLong(
                "SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview " +
                "WHERE interview_time BETWEEN :s AND :e", startDate, endDate);

        Long offerJobCount = scalarLong(
                "SELECT COUNT(DISTINCT job_id) FROM miaopin_interview " +
                "WHERE entry_status = 'OFFERED' " +
                "AND interview_time BETWEEN :s AND :e", startDate, endDate);

        Long onboardedCount = scalarLong(
                "SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview " +
                "WHERE entry_status = 'ONBOARDED' " +
                "AND interview_time BETWEEN :s AND :e", startDate, endDate);

        Double hireCompletionRate = scalarDouble(
                "SELECT CAST(SUM(CASE WHEN i.entry_status = 'ONBOARDED' THEN j.hc_count ELSE 0 END) AS DOUBLE) " +
                "  / NULLIF(SUM(j.hc_count), 0) " +
                "FROM miaopin_job j LEFT JOIN miaopin_interview i " +
                "  ON i.job_id = j.id AND i.entry_status = 'ONBOARDED' " +
                "WHERE j.deleted = FALSE", null, null);

        Double keyHireCompletionRate = scalarDouble(
                "SELECT CAST(SUM(CASE WHEN i.entry_status = 'ONBOARDED' THEN j.hc_count ELSE 0 END) AS DOUBLE) " +
                "  / NULLIF(SUM(j.hc_count), 0) " +
                "FROM miaopin_job j LEFT JOIN miaopin_interview i " +
                "  ON i.job_id = j.id AND i.entry_status = 'ONBOARDED' " +
                "WHERE j.deleted = FALSE AND j.is_key_position = TRUE", null, null);

        Double arrivalRate = scalarDouble(
                "SELECT CAST(COUNT(CASE WHEN entry_status = 'ONBOARDED' THEN 1 END) AS DOUBLE) " +
                "  / NULLIF(COUNT(CASE WHEN entry_status = 'OFFERED' THEN 1 END), 0) " +
                "FROM miaopin_interview " +
                "WHERE interview_time BETWEEN :s AND :e", startDate, endDate);

        Double hireConversionRate = scalarDouble(
                "SELECT CAST(COUNT(CASE WHEN entry_status = 'ONBOARDED' THEN 1 END) AS DOUBLE) " +
                "  / NULLIF(COUNT(DISTINCT candidate_id), 0) " +
                "FROM miaopin_interview " +
                "WHERE interview_time BETWEEN :s AND :e", startDate, endDate);

        return new OverviewResp(
                nz(talentPoolTotal),
                nz(interviewCount),
                nz(offerJobCount),
                nz(onboardedCount),
                pct(hireCompletionRate),
                pct(keyHireCompletionRate),
                pct(arrivalRate),
                pct(hireConversionRate)
        );
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<CandidateTrendResp> candidateTrend(LocalDate startDate, LocalDate endDate) {
        List<Object[]> rows = em.createNativeQuery(
                "SELECT DATE(created_at) AS d, COUNT(*) AS c FROM miaopin_candidate " +
                "WHERE created_at BETWEEN :s AND :e " +
                "GROUP BY DATE(created_at) ORDER BY d")
                .setParameter("s", ts(startDate.atStartOfDay()))
                .setParameter("e", ts(endDate.atTime(23, 59, 59)))
                .getResultList();
        List<CandidateTrendResp> out = new ArrayList<>();
        for (Object[] r : rows) {
            Date d = (Date) r[0];
            Number c = (Number) r[1];
            out.add(new CandidateTrendResp(d.toLocalDate(), c.longValue()));
        }
        return out;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<JobCategoryDistResp> jobCategoryDistribution(LocalDate startDate, LocalDate endDate) {
        List<Object[]> rows = em.createNativeQuery(
                "SELECT category, COUNT(*) AS c FROM miaopin_job " +
                "WHERE deleted = FALSE " +
                "AND created_at BETWEEN :s AND :e " +
                "GROUP BY category ORDER BY c DESC")
                .setParameter("s", ts(startDate.atStartOfDay()))
                .setParameter("e", ts(endDate.atTime(23, 59, 59)))
                .getResultList();
        List<JobCategoryDistResp> out = new ArrayList<>();
        for (Object[] r : rows) {
            out.add(new JobCategoryDistResp((String) r[0], ((Number) r[1]).longValue()));
        }
        return out;
    }

    @Override
    public FunnelResp funnel(LocalDate startDate, LocalDate endDate) {
        long applied = scalarLong(
                "SELECT COUNT(*) FROM miaopin_candidate WHERE created_at BETWEEN :s AND :e",
                startDate, endDate);
        long screened = scalarLong(
                "SELECT COUNT(*) FROM miaopin_candidate " +
                "WHERE interview_status NOT IN ('TO_SCREEN','TO_EVALUATE') " +
                "AND created_at BETWEEN :s AND :e", startDate, endDate);
        long firstRound = scalarLong(
                "SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview " +
                "WHERE round_code = 'FIRST_ROUND' AND interview_time BETWEEN :s AND :e",
                startDate, endDate);
        long secondRound = scalarLong(
                "SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview " +
                "WHERE round_code = 'SECOND_ROUND' AND interview_time BETWEEN :s AND :e",
                startDate, endDate);
        long offered = scalarLong(
                "SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview " +
                "WHERE entry_status IN ('OFFERED','PENDING_JOIN','ONBOARDED') " +
                "AND interview_time BETWEEN :s AND :e", startDate, endDate);
        long onboarded = scalarLong(
                "SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview " +
                "WHERE entry_status = 'ONBOARDED' AND interview_time BETWEEN :s AND :e",
                startDate, endDate);
        return new FunnelResp(applied, screened, firstRound, secondRound, offered, onboarded);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<DepartmentProgressResp> departmentProgress() {
        List<Object[]> rows = em.createNativeQuery(
                "SELECT j.department, " +
                "       CAST(SUM(j.hc_count) AS INT) AS total, " +
                "       CAST(SUM(CASE WHEN i.entry_status = 'ONBOARDED' THEN j.hc_count ELSE 0 END) AS INT) AS onboarded " +
                "FROM miaopin_job j LEFT JOIN miaopin_interview i " +
                "  ON i.job_id = j.id AND i.entry_status = 'ONBOARDED' " +
                "WHERE j.deleted = FALSE " +
                "GROUP BY j.department ORDER BY total DESC")
                .getResultList();
        List<DepartmentProgressResp> out = new ArrayList<>();
        for (Object[] r : rows) {
            String dept = (String) r[0];
            int total = ((Number) r[1]).intValue();
            int onb = ((Number) r[2]).intValue();
            double rate = total == 0 ? 0.0 : Math.round((onb * 10000.0) / total) / 100.0;
            out.add(new DepartmentProgressResp(dept, total, onb, rate));
        }
        return out;
    }

    // ---- helpers ----

    private Long scalarLong(String sql, LocalDate startDate, LocalDate endDate) {
        var q = em.createNativeQuery(sql);
        if (startDate != null) q.setParameter("s", ts(startDate.atStartOfDay()));
        if (endDate != null) q.setParameter("e", ts(endDate.atTime(23, 59, 59)));
        Object r = q.getSingleResult();
        return r == null ? 0L : ((Number) r).longValue();
    }

    private Double scalarDouble(String sql, LocalDate startDate, LocalDate endDate) {
        var q = em.createNativeQuery(sql);
        if (startDate != null) q.setParameter("s", ts(startDate.atStartOfDay()));
        if (endDate != null) q.setParameter("e", ts(endDate.atTime(23, 59, 59)));
        Object r = q.getSingleResult();
        return r == null ? 0.0 : ((Number) r).doubleValue();
    }

    private static long nz(Long v) { return v == null ? 0L : v; }
    private static double pct(Double v) { return v == null ? 0.0 : Math.round(v * 10000) / 100.0; }

    private static java.sql.Timestamp ts(java.time.LocalDateTime t) {
        return java.sql.Timestamp.valueOf(t);
    }
}
