package com.miaopin.modules.ai.service;

import com.miaopin.modules.ai.dto.AiReportResp;
import com.miaopin.modules.ai.dto.DownloadReportResp;
import com.miaopin.modules.ai.dto.ShareReportResp;

public interface ReportService {

    AiReportResp getReport(Long reportId);

    AiReportResp getLatestByCandidate(Long candidateId);

    DownloadReportResp download(Long reportId);

    ShareReportResp share(Long reportId, Integer ttlHours);
}
