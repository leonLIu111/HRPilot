package com.miaopin.modules.ai.service.impl;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.ai.converter.ReportConverter;
import com.miaopin.modules.ai.dto.AiReportResp;
import com.miaopin.modules.ai.dto.DownloadReportResp;
import com.miaopin.modules.ai.dto.ShareReportResp;
import com.miaopin.modules.ai.service.ReportService;
import com.miaopin.modules.ai_evaluation_report.entity.AiEvaluationReportEntity;
import com.miaopin.modules.ai_evaluation_report.repository.AiEvaluationReportRepository;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.candidate.repository.CandidateRepository;
import com.miaopin.modules.job.entity.JobEntity;
import com.miaopin.modules.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

/**
 * AI 报告读取 / 下载 / 分享（Phase 8）。
 *
 * 设计要点：
 * - getReport / getLatestByCandidate：Entity → Resp 转换走 ReportConverter，
 *   候选人姓名与岗位名称做冗余读取以减少前端二次请求。
 * - download / share：Phase 8 仅 Mock，返回稳定响应；真实 PDF 与短链服务
 *   放入 P1，本阶段不实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final AiEvaluationReportRepository reportRepository;
    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;

    @Override
    @Transactional(readOnly = true)
    public AiReportResp getReport(Long reportId) {
        AiEvaluationReportEntity entity = mustGetReport(reportId);
        CandidateEntity candidate = loadCandidate(entity.getCandidateId());
        JobEntity job = loadJob(entity.getJobId());
        return ReportConverter.toResp(entity, candidate, job);
    }

    @Override
    @Transactional(readOnly = true)
    public AiReportResp getLatestByCandidate(Long candidateId) {
        AiEvaluationReportEntity entity = reportRepository
                .findFirstByCandidateIdOrderByCreatedAtDesc(candidateId)
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND,
                        "该候选人暂无 AI 评估报告: id=" + candidateId));
        CandidateEntity candidate = loadCandidate(candidateId);
        JobEntity job = loadJob(entity.getJobId());
        return ReportConverter.toResp(entity, candidate, job);
    }

    @Override
    @Transactional(readOnly = true)
    public DownloadReportResp download(Long reportId) {
        AiEvaluationReportEntity entity = mustGetReport(reportId);
        // Phase 8 Mock：返回稳定响应。真实 PDF 在 P1 阶段生成（iText / OpenPDF）。
        long sizeBytes = estimatePdfSizeBytes(entity);
        String url = "https://cdn.miaopin.local/mock/reports/" + entity.getReportNo() + ".pdf";
        log.info("Mock download report id={} reportNo={} size={}B",
                reportId, entity.getReportNo(), sizeBytes);
        return new DownloadReportResp(
                entity.getId(),
                entity.getReportNo(),
                "pdf",
                sizeBytes,
                url,
                Instant.now().toString()
        );
    }

    @Override
    public ShareReportResp share(Long reportId, Integer ttlHours) {
        AiEvaluationReportEntity entity = mustGetReport(reportId);
        int safeTtl = (ttlHours == null || ttlHours <= 0) ? 24 : Math.min(ttlHours, 24 * 30);
        String token = generateShareToken(entity.getId());
        Instant expireAt = Instant.now().plus(safeTtl, ChronoUnit.HOURS);
        String url = "https://share.miaopin.local/r/" + token;
        log.info("Mock share report id={} ttlHours={} token={}", reportId, safeTtl, token);
        return new ShareReportResp(
                entity.getId(),
                token,
                url,
                expireAt.truncatedTo(ChronoUnit.SECONDS).toString()
        );
    }

    /* ----------------- helpers ----------------- */

    private AiEvaluationReportEntity mustGetReport(Long id) {
        return reportRepository.findById(id)
                .filter(e -> !e.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND,
                        "AI 评估报告不存在: id=" + id));
    }

    private CandidateEntity loadCandidate(Long id) {
        if (id == null) return null;
        return candidateRepository.findById(id).orElse(null);
    }

    private JobEntity loadJob(Long id) {
        if (id == null) return null;
        return jobRepository.findById(id).orElse(null);
    }

    private long estimatePdfSizeBytes(AiEvaluationReportEntity e) {
        int bodyLen = (e.getRadarJson() == null ? 0 : e.getRadarJson().length())
                + (e.getAnalysisJson() == null ? 0 : e.getAnalysisJson().length());
        return 18_000L + bodyLen;
    }

    private static final SecureRandom RNG = new SecureRandom();

    private String generateShareToken(Long reportId) {
        byte[] bytes = new byte[12];
        RNG.nextBytes(bytes);
        String ts = DateTimeFormatter.ofPattern("yyMMddHHmmss")
                .format(java.time.LocalDateTime.now());
        return ts + "-" + HexFormat.of().formatHex(bytes);
    }
}